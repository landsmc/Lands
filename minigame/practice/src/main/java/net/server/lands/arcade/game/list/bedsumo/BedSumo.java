package net.server.lands.arcade.game.list.bedsumo;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.arcade.user.provider.types.bedsumo.BedSumoUser;
import net.server.lands.engine.Constant;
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
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.PlayerInventory;

import java.util.UUID;

@IgnoreEvent
public class BedSumo extends Arcade {

    public BedSumo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_BED_SUMO_1V1, mapSource, minRooms, maxRooms);

        setStyle(ArcadeStyle.BED);
    }

    @Override
    public void handleQuit(Player player) {
        BlockBreakerApi.remove(player.getUniqueId());
    }

    @Override
    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        sidebar.addRow("lives", "§eVidas:");

        for (BedSumoUser user : arena.getUsers(BedSumoUser.class)) {

            TeamPreset team = user.getTeam();

            if (team == null) continue;

            sidebar.addRow(team.getCodeId(), user.getColoredName() + ": §7" + user.getLives() + "§c" + Constant.HEART_SYMBOL);
        }
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (BedSumoUser user : arena.getUsers(BedSumoUser.class)) {

            TeamPreset team = user.getTeam();

            if (team == null) continue;

            sidebar.updateRow(team.getCodeId(), user.getColoredName() + ": §7" + user.getLives() + "§c" + Constant.HEART_SYMBOL);
        }
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            BedSumoUser user = (BedSumoUser) BedSumoUser.of(player.getUniqueId());

            TeamPreset team = user.getTeam();

            PlayerInventory inv = player.getInventory();

            inv.clear();

            inv.setItem(0, Item.of(Material.SHEARS, "§bTesoura").unbreakable());
            inv.setItem(1, Item.of(Material.WOOL, ColorUtil.getIdByColor(team.getColor()), 32));

            BukkitUtil.sendLeatherArmor(player, team.getRgb());

            player.updateInventory();
        } else
            handleDefaultHotbar(player);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {

            BedSumoUser user = (BedSumoUser) BedSumoUser.of(player.getUniqueId());

            if (user == null) {
                event.setCancelled(true);
                return;
            }

            TeamPreset team = user.getTeam();

            Arena arena = user.getArena();

            Block block = event.getBlock();

            Material type = block.getType();

            boolean destruct = type.name().contains("BED") || type == Material.WOOL;

            if (!destruct) {
                event.setCancelled(true);
                return;
            }

            if (type.name().contains("BED")) {
                Location location = block.getLocation();

                TeamPreset found = arena.getTeamByBed(location);

                event.setCancelled(true);

                if (team.isYourBed(location)) {
                    player.sendMessage("§cVocê não pode destruir a sua própria cama.");
                    return;
                }

                if (found == null) {
                    player.sendMessage("§cA cama do time não foi encontrada.");
                    return;
                }

                boolean end = false;

                UUID userId = found.getMembers().stream().findFirst().orElse(null);

                BedSumoUser bedUser = null;
                if (userId != null) {
                    bedUser = (BedSumoUser) BedSumoUser.of(userId);

                    if (bedUser.died()) {
                        end = true;
                    } else
                        bedUser.setLives(bedUser.getLives() - 1);
                }

                arena.getPlayers().forEach(target -> BlockBreakerApi.remove(target.getUniqueId()));

                arena.send("",
                        "§f§lCAMA DESTRUÍDA §f" + Constant.ARROW_SYMBOL + "§7 A " + found.getColor() + "Cama do " + found.getName()
                                + "§7 foi destruída por " + team.getColor() + player.getName() + "§7.",
                        "");

                arena.sound(Sound.ENDERDRAGON_GROWL, 13, 1);

                arena.getRollbackBlocks().forEach(rollbackBlock -> {
                    if (rollbackBlock != null && rollbackBlock.getBlock() != null)
                        rollbackBlock.getBlock().setType(Material.AIR);
                });
                arena.getRollbackBlocks().clear();

                arena.setState(end ? RoomState.ENDING : RoomState.STARTING);

                // Acabou, setar morto nos jogadores
                if (end)
                    bedUser.setState(PlayerState.DIED);

            } else if (type == Material.WOOL) {

                int blockId = block.getData(), teamId = ColorUtil.getIdByColor(team.getColor());

                BlockBreakerApi.remove(block.getLocation());

                block.setType(Material.AIR);

                // Se for a lã de outro time, não ir para o inventário
                if (blockId != teamId) return;

                int totalItems = BukkitUtil.getItemAmount(player, Material.WOOL);

                if (totalItems < 32)
                    player.getInventory().addItem(Item.of(Material.WOOL, teamId));
            }
        }
    }

    @EventHandler
    public void onBlockPLace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {

            BedSumoUser user = (BedSumoUser) BedSumoUser.of(player.getUniqueId());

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

            BlockBreakerApi.handleBreakEffect(player.getUniqueId(), block, 5);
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
}
