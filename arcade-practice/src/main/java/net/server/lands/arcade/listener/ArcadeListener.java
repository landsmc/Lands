package net.server.lands.arcade.listener;

import net.server.lands.arcade.Practice;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.DeathStyle;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.map.rollback.RollbackBlock;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ArcadeListener implements Listener {

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        Player player = event.getSender();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        TagBuilder tag = user.getTag();

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.PLAYING)) {
            player.sendMessage("§cNão é possível enviar mensagens neste momento.");
            return;
        }

        arena.send(tag.getColor() + user.getProfile().getNickname() + ": §f" + event.getMessage());
    }

    @EventHandler
    public void onUpdater(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (ArcadeHandler handler : Practice.getManager().getArcade().getArcades()) {
                if (handler.getArenas().isEmpty()) continue;

                Arcade arcade = (Arcade) handler;

                List<Arena> arenas = new ArrayList<>(arcade.getArenas())
                        .stream().map(arena -> (Arena) arena)
                        .collect(Collectors.toList());

                for (Arena arena : arenas) {
                    arena.pulse();

                    if (arena.isState(RoomState.PLAYING)) {
                        for (Player player : arena.getPlayers()) {
                            User user = (User) User.of(player.getUniqueId());

                            if (user != null)
                                arcade.updateTeamStyle(arena, user.getSidebar());
                        }
                    }
                }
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

        if (!arena.isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (arena.getArcade().hasFlag(ArcadeFlag.DROP_ALL)) {
            event.setCancelled(false);
            return;
        }

        event.setCancelled(stack.isSword());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        // Bloquear interação com armadura
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();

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

    @EventHandler(priority = EventPriority.LOW)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isPlayer()) return;

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        if (arena.isState(RoomState.STARTING) && arcade.hasFlag(ArcadeFlag.WITHOUT_MOVING_STARTING)) {
            if (event.getTo().getY() > event.getFrom().getY())
                player.teleport(user.getTeam().getSpawn());

            player.setWalkSpeed(0f);
            return;
        }

        Location to = event.getTo(), spawn = arena.getLocation("spawn");

        if (to.getY() <= (spawn.getY() - 20)) {
            if (!user.isProtected()) {
                User killer = user.inCombat() ? (User) User.of(user.getCombat().getTarget().getUniqueId()) : null;

                arcade.handleDied(user, killer, DeathStyle.VOID);
            } else
                player.teleport(spawn);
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

    @EventHandler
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

        if (!arena.isReversible(block) && !(arcade.getBlocksAllowedToBreak().contains(block.getType()) || block.getType().name().contains("BED"))) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode quebrar este bloco.");
            return;
        }

        event.setCancelled(false);

        arena.addRollBack(block, RollbackBlock.RollbackType.REMOVE_BLOCK);
    }
}