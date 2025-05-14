package net.server.lands.arcade.game.list.pearlfight;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.engine.api.arcade.objects.death.DeathStyle;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.types.pearl.PearlFightUser;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.util.breaker.BlockBreakerApi;
import net.server.lands.engine.bukkit.util.breaker.objects.BlockBreak;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.event.list.block.BlockBreakerReturnEvent;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;

@IgnoreEvent
public class PearlFight extends Arcade {

    public PearlFight(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_PEARL_FIGHT_1V1, mapSource, minRooms, maxRooms);

        setStyle(ArcadeStyle.POINT);
    }

    @Override
    public void spawn(Player player, Arena arena) {
        List<Location> spawnList = arena.getSpawnList();

        if (!spawnList.isEmpty()) {
            Location spawn = spawnList.get(Engine.getRandom().nextInt(spawnList.size()));

            if (spawn != null)
                player.teleport(spawn);
        }
    }

    @Override
    public void handleQuit(Player player) {
        BlockBreakerApi.remove(player.getUniqueId());
    }

    @Override
    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        sidebar.addRow("lives", "§eVidas:");

        for (PearlFightUser user : arena.getUsers(PearlFightUser.class)) {

            TeamPreset team = user.getTeam();

            if (team == null) continue;

            sidebar.addRow(team.getCodeId(), user.getColoredName() + ": §7" + user.getLives() + "§c" + Constant.HEART_SYMBOL);
        }
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (PearlFightUser user : arena.getUsers(PearlFightUser.class)) {

            TeamPreset team = user.getTeam();

            if (team == null) continue;

            sidebar.updateRow(team.getCodeId(), user.getColoredName() + ": §7" + user.getLives() + "§c" + Constant.HEART_SYMBOL);
        }
    }

    @Override
    public int getRespawnTime() {
        return 3;
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            User user = (User) User.of(player.getUniqueId());

            PlayerInventory inv = player.getInventory();

            inv.clear();

            BukkitUtil.sendLeatherArmor(player, user.getTeam().getRgb());

            inv.setItem(0, new Item(Material.STICK)
                    .name("§bVarinha")
                    .lore("§7Repulsão I")
                    .flags(ItemFlag.values())
                    .unbreakable()
                    .enchantment(Enchantment.KNOCKBACK, 1));

            inv.setItem(1, Item.of(Material.WOOL, ColorUtil.getIdByColor(user.getTeam().getColor()), 16));
            inv.setItem(2, new Item(Material.ENDER_PEARL, 6));

            inv.setItem(3, Item.of(Material.SHEARS, "§bTesoura",
                            "§7Inquebrável ∞")
                    .flags(ItemFlag.values())
                    .unbreakable());

            player.updateInventory();
        } else
            handleDefaultHotbar(player);
    }

    @Override
    public void handlePoint(Arena arena, User userObj, User killerObj, DeathStyle death) {
        if (!(userObj instanceof PearlFightUser user)) return;

        if (user.died()) {
            arena.getTeamsList().stream().filter(team -> !team.equals(user.getTeam())).findFirst().ifPresent(arena::setWinner);

            arena.setState(RoomState.ENDING);
            user.setState(PlayerState.DIED);
            return;
        }

        user.setState(PlayerState.RESPAWNING);
        user.setLives(user.getLives() - 1);
    }

    @EventHandler
    public void onCactusPhysics(BlockPhysicsEvent event) {
        if (event.getBlock().getType() == Material.CACTUS)
            event.setCancelled(true);
    }

    @EventHandler
    public void onWoolBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {

            PearlFightUser user = (PearlFightUser) PearlFightUser.of(player.getUniqueId());

            if (user == null) {
                event.setCancelled(true);
                return;
            }

            TeamPreset team = user.getTeam();

            Block block = event.getBlock();

            if (block.getType() != Material.WOOL) {
                event.setCancelled(true);
                return;
            }

            int blockId = block.getData(), teamId = ColorUtil.getIdByColor(team.getColor());

            BlockBreakerApi.remove(block.getLocation());

            block.setType(Material.AIR);

            // Se for a lã de outro time, não ir para o inventário
            if (blockId != teamId) return;

            int totalItems = BukkitUtil.getItemAmount(player, Material.WOOL);

            if (totalItems < 16)
                player.getInventory().addItem(Item.of(Material.WOOL, teamId));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onWoolPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {

            PearlFightUser user = (PearlFightUser) PearlFightUser.of(player.getUniqueId());

            if (user == null) {
                event.setCancelled(true);
                return;
            }

            Block block = event.getBlockPlaced();

            if (isNearSpawn(player, block.getLocation())) {
                event.setCancelled(true);
                return;
            }

            if (block.getType() != Material.WOOL) {
                event.setCancelled(true);
                return;
            }

            event.setCancelled(false);

            BlockBreakerApi.handleBreakEffect(player.getUniqueId(), block, 3);
        }
    }

    @EventHandler
    public void onWoolReturn(BlockBreakerReturnEvent event) {
        BlockBreak blockBreak = event.getBlock();

        if (blockBreak.hasOwner()) {
            Player owner = blockBreak.getOwner();

            if (isAllowedToReceive(owner)) {

                int blockId = blockBreak.getBlockId();

                owner.getInventory().addItem(Item.of(Material.WOOL, blockId));
            }
        }
    }

    @EventHandler
    public void onEnderTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (inArcade(player)) {
            PearlFightUser user = (PearlFightUser) PearlFightUser.of(player.getUniqueId());

            if (user == null) return;

            Arena arena = user.getArena();

            if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {

                if (!arena.isState(RoomState.PLAYING)) {
                    event.setCancelled(true);
                    return;
                }

                event.setCancelled(!user.isState(PlayerState.PLAYING));
            }
        }
    }
}
