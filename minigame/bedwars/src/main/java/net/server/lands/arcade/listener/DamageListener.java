package net.server.lands.arcade.listener;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageTargetEvent;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class DamageListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerDamage(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arcade arcade = user.getArena().getArcade();

        if (!arcade.hasFlag(ArcadeFlag.DAMAGE)) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(user.isProtected());

        /* Evento não cancelado */
        if (!event.isCancelled() && event.died()) {
            event.setCancelled(true);

            User killer = user.inCombat() ? (User) User.of(user.getCombat().getTarget().getUniqueId()) : null;

            arcade.handleDeath(user.getArena(), user, killer, Arcade.DeathCause.PLAYER);
        }
    }

    @EventHandler
    public void onVoid(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || user.getTeam() == null) return;

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        Location to = event.getTo(),
                spawn = user.getTeam().getSpawn();

        if (to.getY() <= spawn.getY() - 80) {
            if (!user.isProtected()) {
                player.teleport(player.getLocation().clone().add(0, spawn.getY() + 35, 0));

                User killer = user.inCombat() ? (User) User.of(user.getCombat().getTarget().getUniqueId()) : null;

                arcade.handleDeath(arena, user, killer, Arcade.DeathCause.VOID);
            } else
                player.teleport(spawn);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {
        Player target = event.getTarget(), damager = event.getDamager();

        User user = (User) User.of(target.getUniqueId()), killer = (User) User.of(damager.getUniqueId());

        if (user == null || killer == null) {
            event.setCancelled(true);
            return;
        }

        Arcade arcade = user.getArena().getArcade();

        if (damager.equals(target)) {
            event.setCancelled(true);
            return;
        }

        if (user.isProtected() || killer.isProtected()) {
            event.setCancelled(true);
            return;
        }

        if (!arcade.hasFlag(ArcadeFlag.DAMAGE) || !arcade.equals(killer.getArena().getArcade())) {
            event.setCancelled(true);
            return;
        }

        if (killer.getTeam().equals(user.getTeam())) {
            event.setCancelled(true);
            return;
        }

        if (!event.isCancelled()) {
            if (event.died()) {
                event.setCancelled(true);

                arcade.handleDeath(user.getArena(), user, killer, Arcade.DeathCause.PLAYER);
            } else
                user.setCombat(damager);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onDeadByMonster(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player player && event.getDamager() instanceof Creature creature) {

            User user = (User) User.of(player.getUniqueId());

            if (user == null || user.isProtected() || !user.isState(PlayerState.PLAYING)) {
                event.setCancelled(true);
                return;
            }

            Arcade arcade = user.getArcade();

            boolean dead = (player.getHealth() - event.getFinalDamage()) <= 0.5;

            if (dead) {
                event.setCancelled(true);

                if (creature.getTarget() != null && creature.getTarget().equals(player))
                    creature.setTarget(null);

                arcade.handleDeath(user.getArena(), user, null, Arcade.DeathCause.PLAYER);
            }
        }
    }
}
