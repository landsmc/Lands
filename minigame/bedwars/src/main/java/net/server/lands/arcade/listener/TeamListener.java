package net.server.lands.arcade.listener;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.context.objects.tracker.UserTracker;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.particle.ParticleApi;
import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.service.event.list.update.type.list.SyncUpdateEvent;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.bukkit.util.protocol.ProtocolHandler;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.text.DecimalFormat;

public class TeamListener implements Listener {

    @EventHandler
    public void onTracking(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (UserModel model : User.getList()) {
                if (!(model instanceof User user)) continue;

                if (!(user.isPlayer() || user.isState(PlayerState.PLAYING))) continue;

                Player player = user.getPlayer();

                UserTracker tracker = user.getContext().getTracker();

                if (tracker.isValid()) {
                    User tracking = (User) User.of(tracker.getTracking());

                    if (tracking == null || !tracking.isPlayer() || !tracking.isState(PlayerState.PLAYING)
                            || !user.getArena().equals(tracking.getArena())) {
                        tracker.cancel();

                        BukkitUtil.removeItemByType(player, Material.COMPASS);
                        continue;
                    }

                    Player trackingPlayer = tracking.getPlayer();

                    double distance = player.getLocation().distance(trackingPlayer.getLocation());

                    Team team = tracker.getTeam();

                    player.setCompassTarget(trackingPlayer.getLocation());

                    ProtocolHandler.sendBar(player, String.format("§eRastreando: %s §eDistância: §b%s",
                            team.getColor() + trackingPlayer.getName(),
                            new DecimalFormat("#.#").format(distance) + "m"));
                }
            }
        }
    }

    @EventHandler
    public void onAutoRegeneration(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (Room room : BukkitEngine.getManager().getArcade().getArenas()) {
                if (!(room instanceof Arena arena)) continue;

                for (Team team : arena.getTeamList()) {
                    if (team == null || team.isDead() || !team.getUpgrade().isAutoRegeneration()) continue;

                    Location base = team.getSpawn();

                    team.getPlayers().forEach(player -> {
                        if (player == null) return;

                        if (team.inIsland(player) && !player.hasPotionEffect(PotionEffectType.REGENERATION))
                            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 6, 0));
                    });

                    ParticleApi.spawnHappyParticles(base, team.getArea().getFrontAndBack() - 5, 20, 10, 3.5);
                }
            }
        }
    }

    @EventHandler
    public void onExecuteTrap(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING) || user.isImmuneTraps()) return;

        Arena arena = user.getArena();

        for (Team team : arena.getTeamList()) {
            if (team == null || team.getSpawn() == null || team.getTraps().isEmpty() || user.getTeam().equals(team))
                continue;

            if (team.inIsland(player) && !team.isInvader(player.getUniqueId())) {
                team.setInvader(player);
                break;
            }
        }
    }
}
