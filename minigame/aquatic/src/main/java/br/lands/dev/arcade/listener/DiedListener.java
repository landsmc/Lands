package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.death.DeathStyle;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class DiedListener implements Listener {

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isState(PlayerState.PLAYING)) return;

        Arena arena = user.getArena();

        Arcade arcade = arena.getArcade();

        Location to = event.getTo(), spawn = arena.getLocation("spawn");

        Block self = to.getBlock().getRelative(BlockFace.SELF);

        if (arena.isState(RoomState.PLAYING) && self.getType().equals(Material.STATIONARY_WATER)) {
            User killer = user.inCombat()
                    ? (User) User.of(user.getCombat().getTarget().getUniqueId())
                    : null;

            arcade.handleDied(user, killer, DeathStyle.WATER);
            return;
        }

        if (to.getY() <= (spawn.getY() - 30)) {
            if (!user.isProtected()) {
                User killer = user.inCombat()
                        ? (User) User.of(user.getCombat().getTarget().getUniqueId())
                        : null;

                arcade.handleDied(user, killer, DeathStyle.VOID);
            } else
                player.teleport(spawn);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDamage(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arena arena = user.getArena();

        Arcade arcade = user.getArcade();

        /* Condições da Partida */
        if (arena.isState(RoomState.PLAYING)) {
            if (!arcade.hasFlag(ArcadeFlag.DAMAGE)) {
                event.setCancelled(true);
                return;
            }

            if (arcade.hasFlag(ArcadeFlag.ONLY_PLAYER_DAMAGE) && !event.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)) {
                event.setCancelled(true);
                return;
            }

            if (event.getCause().equals(EntityDamageEvent.DamageCause.FALL) && !arcade.hasFlag(ArcadeFlag.FALL_DAMAGE)) {
                event.setCancelled(true);
                return;
            }
        }

        event.setCancelled(user.isProtected());

        /* Evento não cancelado */
        if (!event.isCancelled() && event.died()) {
            event.setDamage(0);
            event.setCancelled(true);

            User killer = user.inCombat() ? (User) User.of(user.getCombat().getTarget().getUniqueId()) : null;

            arcade.handleDied(user, killer, DeathStyle.ENTITY);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {
        Player damager = event.getDamager(), target = event.getTarget();

        User user = (User) User.of(target.getUniqueId()), killer = (User) User.of(damager.getUniqueId());

        if (user == null || killer == null) {
            event.setCancelled(true);
            return;
        }

        if (damager.equals(target)) {
            event.setCancelled(true);
            return;
        }

        Arcade arcade = user.getArcade();

        if (user.isProtected() || killer.isProtected()) {
            event.setCancelled(true);
            return;
        }

        if (!arcade.hasFlag(ArcadeFlag.DAMAGE) || !arcade.equals(killer.getArcade())) {
            event.setCancelled(true);
            return;
        }

        if (!event.isCancelled()) {

            if (arcade.hasFlag(ArcadeFlag.NOT_WITHDRAW)) {
                event.setDamage(0);
                return;
            }

            if (event.died()) {
                event.setDamage(0);
                event.setCancelled(true);

                arcade.handleDied(user, killer, DeathStyle.ENTITY);
            } else {
                user.setCombat(damager);
                killer.setCombat(target);
            }
        }
    }
}