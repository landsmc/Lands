package net.server.lands.arcade.listener;

import net.server.lands.arcade.Practice;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.map.rollback.RollbackBlock;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.SyncUpdateEvent;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ArcadeListener implements Listener {

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        Player player = event.getSender();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.PLAYING)) {
            player.sendMessage("§cNão é possível enviar mensagens neste momento.");
            return;
        }

        Stream<User> stream = User.getList().stream()
                .filter(target -> arena.getPlayers().stream().anyMatch(targetPlayer -> targetPlayer.getUniqueId().equals(target.getPlayer().getUniqueId())))
                .map(target -> (User) target);

        if (!user.isVanish())
            stream = stream.filter(target -> target.isState(user.getState()));

        String stateTitle = user.isSpectator()
                ? "§7(ESPECTADOR) "
                : user.isState(PlayerState.DIED)
                ? "§7(MORTO) "
                : "";

        PracticeMember member = user.getMember();

        TagBuilder tag = user.getProfile().getTag();

        Medal medal = user.getProfile().getMedal();

        String team_display = user.getTeam().getBrackets();

        stream.forEach(target -> {
            Player targetPlayer = target.getPlayer();

            if (targetPlayer != null)
                targetPlayer.sendMessage(
                        stateTitle
                        + team_display
                        + (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                        + " " + member.getLevelId()
                        + " " + tag.getByPrefix(target.getProfile().getTagPrefix())
                        + user.getProfile().getNickname()
                        + ": §f" + event.getMessage()
                );
        });
    }

    @EventHandler
    public void onUpdater(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (ArcadeHandler handler : Practice.getManager().getArcade().getArcades()) {
                if (handler.getArenas().isEmpty()) continue;

                Arcade arcade = (Arcade) handler;

                List<Arena> arenas = new ArrayList<>(arcade.getArenas())
                        .stream().map(arena -> (Arena) arena)
                        .toList();

                arenas.forEach(Arena::handleTimer);
            }
        }

        /* Atualizando barras de Progresso */
        if (event.isType(UpdateType.TICK)) {
            BukkitEngine.getManager().getCooldown().getCooldownMap().forEach((id, list) -> {
                Player player = Bukkit.getPlayer(id);

                if (player == null) return;

                User user = (User) User.of(player.getUniqueId());

                if (user == null || !user.isPlayer() || !user.isPlayer()) return;

                // Atualizando barra de progressão
                Arcade arcade = user.getArcade();

                if (arcade.hasFlag(ArcadeFlag.LEVEL_BAR_XP))
                    list.stream().findFirst().ifPresent(cooldown -> BukkitUtil.updateLevelBar(player, cooldown.getEndTime(), (int) cooldown.getDuration()));
            });
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arena arena = user.getArena();

        ItemStack stack = event.getItemDrop().getItemStack();

        if (stack == null || stack.isType(Material.AIR)) return;

        Arcade arcade = arena.getArcade();

        if (arcade.hasFlag(ArcadeFlag.NOT_DROP)) {
            event.setCancelled(true);
            return;
        }

        if (!arena.isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (arcade.hasFlag(ArcadeFlag.DROP_ALL)) {
            event.setCancelled(false);
            return;
        }

        event.setCancelled(stack.isSword());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        // Bloquear interação com armadura
        if (event.getWhoClicked() instanceof Player player) {

            Inventory clicked = event.getClickedInventory();

            if (clicked == null) return;

            User user = (User) User.of(player.getUniqueId());

            if (user == null || !user.isPlayer()) return;

            Arena arena = user.getArena();

            if (arena.isState(RoomState.PLAYING) && !arena.getArcade().hasFlag(ArcadeFlag.CAN_MOVE_ARMOR)
                && clicked.getType().equals(InventoryType.PLAYER) && event.getSlot() >= 36 && event.getSlot() <= 39)
                event.setCancelled(true);

        }
    }

    @EventHandler
    public void onBuild(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer()) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        if (!arena.isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (!arcade.hasFlag(ArcadeFlag.BUILD)) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        if (block.getType().isType(Material.SKULL)) {
            event.setCancelled(true);
            return;
        }

        if (arcade.isNearSpawn(player, block.getLocation())) {
            event.setCancelled(true);
            return;
        }

        Location spawn = arena.getLocation("spawn"), blockLocation = block.getLocation();

        if (blockLocation.getBlockY() >= (spawn.getY() + arena.getMap().getBuildLimit())) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode construir no limite de altura.");
            return;
        }

        event.setCancelled(false);

        arena.addRollBack(block, RollbackBlock.RollbackType.PLACE_BLOCK);
    }

    @EventHandler
    public void onBuildBucket(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer()) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        if (!arena.isState(RoomState.PLAYING) || !arcade.hasFlag(ArcadeFlag.BUILD)) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlockClicked();

        Location spawn = arena.getLocation("spawn"), blockLocation = block.getLocation();

        if (blockLocation.getBlockY() >= (spawn.getY() + arena.getMap().getBuildLimit())) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode colocar líquidos no limite de altura.");
            return;
        }

        event.setCancelled(false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer()) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        if (!arena.isState(RoomState.PLAYING) || !arcade.hasFlag(ArcadeFlag.BUILD)) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        if (!arena.isReversible(block) && !(arcade.getBlocksAllowedToBreak().contains(block.getType()))) {
            event.setCancelled(true);

            if (!arcade.hasFlag(ArcadeFlag.NON_BLOCK_BREAK_NOTIFY))
                player.sendMessage("§cVocê não pode quebrar este bloco.");

            return;
        }

        event.setCancelled(false);

        arena.addRollBack(block, RollbackBlock.RollbackType.REMOVE_BLOCK);
    }

    private static final Set<Material> BLOCKS_TO_ROLLBACK = Set.of(Material.OBSIDIAN, Material.COBBLESTONE, Material.STONE);

    @EventHandler
    public void onBlockPhysics(BlockPhysicsEvent event) {
        Block block = event.getBlock();

        if (block.getType() == Material.LAVA || block.getType() == Material.STATIONARY_LAVA) {

            Arena arena = (Arena) Practice.getManager().getArcade().getArena(block.getWorld());

            if (arena == null) return;

            for (BlockFace face : BlockFace.values()) {
                Block relative = block.getRelative(face);

                Material type = relative.getType();

                if (type == Material.WATER || type == Material.STATIONARY_WATER) {

                    Engine.getExecutor().runTask(() -> {
                        Material newType = block.getType();

                        if (BLOCKS_TO_ROLLBACK.contains(newType))
                            arena.addRollBack(block, RollbackBlock.RollbackType.PLACE_BLOCK);
                    }, 1L);

                    break;
                }
            }
        }
    }
}