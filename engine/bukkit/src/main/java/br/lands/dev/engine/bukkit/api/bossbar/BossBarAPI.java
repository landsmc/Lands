package br.lands.dev.engine.bukkit.api.bossbar;

import br.lands.dev.engine.bukkit.api.bossbar.entity.DragonBoss;
import br.lands.dev.engine.bukkit.api.bossbar.entity.WitherBoss;
import com.google.common.base.Preconditions;
import com.viaversion.viaversion.api.Via;
import br.lands.dev.engine.bukkit.BukkitEngine;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BossBarAPI implements Listener {

    private static final Map<UUID, BossBarEntity> entityMap = new ConcurrentHashMap<>();

    public static void setBar(Player player, String message, float percent) {
        Preconditions.checkNotNull(message, "Message cannot be null.");
        Preconditions.checkArgument(percent >= 0F && percent <= 100F, "Percent must be between 0 and 100.");

        var entity = entityMap.computeIfAbsent(player.getUniqueId(), id -> createBoss(player));
        boolean updated = entity.setTitle(message) | entity.setHealth(percent);
        if (updated) entity.update();
    }

    public static void setBar(Player player, String message, int periodSeconds) {
        Preconditions.checkNotNull(message, "Message cannot be null.");
        Preconditions.checkArgument(periodSeconds > 0, "Period must be greater than 0.");

        var entity = entityMap.computeIfAbsent(player.getUniqueId(), id -> createBoss(player));
        if (entity.hasTask()) return;

        entity.setTitle(message);
        entity.setHealth(100F);
        entity.update();

        entity.startTask(new BukkitRunnable() {
            float health = 100F;

            @Override
            public void run() {
                health -= (100F / periodSeconds);
                if (health > 1F) {
                    entity.setHealth(health);
                    entity.update();
                } else {
                    removeBar(player);
                    cancel();
                }
            }
        });
    }

    /**
     * Cria uma bossbar infinita para o jogador até ser removida.
     */
    public static void setInfiniteBar(Player player, String message) {
        Preconditions.checkNotNull(message, "Message cannot be null.");

        var entity = entityMap.computeIfAbsent(player.getUniqueId(), id -> createBoss(player));
        if (entity.hasTask()) entity.cancelTask(); // Garante que não há task ativa

        entity.setTitle(message);
        entity.setHealth(100F);
        entity.update();
    }

    public static boolean hasBar(Player player) {
        return entityMap.containsKey(player.getUniqueId());
    }

    public static void removeBar(Player player) {
        var entity = entityMap.remove(player.getUniqueId());
        if (entity != null) {
            if (entity.hasTask()) entity.cancelTask();
            entity.remove();
        }
    }

    private static BossBarEntity createBoss(Player player) {
        int version = Via.getAPI().getPlayerVersion(player.getUniqueId());
        return version >= 47 ? new WitherBoss(player) : new DragonBoss(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        removeBar(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMoveUpdate(PlayerMoveEvent event) {
        var entity = entityMap.get(event.getPlayer().getUniqueId());

        if (entity != null) entity.move(event);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Bukkit.getScheduler().runTaskLater(BukkitEngine.getInstance(), () -> {
            var entity = entityMap.get(event.getPlayer().getUniqueId());
            if (entity != null) entity.move(event);
        }, 2L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
        var entity = entityMap.get(event.getPlayer().getUniqueId());

        if (entity != null) {
            entity.remove();
            entity.spawn();
            entity.update();
        }
    }
}