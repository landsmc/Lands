package br.lands.dev.engine.bukkit.util.bossbar.controller;

import br.lands.dev.engine.bukkit.util.bossbar.Bossbar;
import br.lands.dev.engine.bukkit.util.bossbar.handler.BossbarHandler;
import br.lands.dev.engine.bukkit.util.bossbar.list.BossbarWither;
import br.lands.dev.engine.bukkit.util.bossbar.list.craft.CraftWitherBossbar;
import br.lands.dev.engine.bukkit.util.bossbar.nms.NMS;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.imanity.imanityspigot.movement.MovementHandler;
import org.imanity.imanityspigot.packet.wrappers.MovementPacketWrapper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BossbarController implements Listener, BossbarHandler, MovementHandler {

    static {
        NMS.registerCustomEntity("WitherBoss", BossbarWither.class, 64);
    }

    private final Plugin plugin;

    private final Map<UUID, Bossbar> spawnedWithers = new HashMap<>();

    public BossbarController(Plugin plugin) {
        this.plugin = plugin;

        Bukkit.getServer().getPluginManager().registerEvents(this, plugin);

        new BukkitRunnable() {

            @Override
            public void run() {
                Bukkit.getOnlinePlayers().forEach(player -> updateBossbar(player));
            }
        }.runTaskTimer(plugin, 20, 20);

        Bukkit.imanity().registerMovementHandler(plugin, this);
    }

    @Override
    public Bossbar getBossbar(Player player) {
        Bossbar bossbar = spawnedWithers.get(player.getUniqueId());

        if (bossbar == null) {
            bossbar = handleBossbar();

            spawnedWithers.put(player.getUniqueId(), bossbar);
        }

        return bossbar;
    }

    @Override
    public boolean hasBossbar(Player player) {
        return spawnedWithers.containsKey(player.getUniqueId());
    }

    @Override
    public void updateBossbar(Player player) {
        Bossbar bossbar = spawnedWithers.get(player.getUniqueId());

        if (bossbar == null) {
            return;
        }

        if (bossbar.isExpired()) {
            clearBossbar(player);
            return;
        }

        bossbar.decreaseDuration();

        if (!bossbar.isSpawned()) {

            bossbar.setSpawned(true);

            Location location = player.getLocation();

            bossbar.setLocation(location.getDirection().multiply(20).add(location.toVector()).toLocation(player.getWorld()));

            NMS.sendPacket(player, bossbar.getSpawnPacket());
        }

        NMS.sendPacket(player, bossbar.getMetaPacket(bossbar.getWatcher()));
    }

    public void updateLocation(Player player, Location location) {

        Bossbar bossbar = spawnedWithers.get(player.getUniqueId());

        if (bossbar == null) {
            return;
        }

        if (!bossbar.isSpawned()) {
            return;
        }

        NMS.sendPacket(player, bossbar.getTeleportPacket(location.getDirection().multiply(32).add(location.toVector()).toLocation(bossbar.getLocation().getWorld())));
    }

    @Override
    public void clearBossbar(Player player) {
        Bossbar bossbar = spawnedWithers.remove(player.getUniqueId());

        if (bossbar == null || !bossbar.isSpawned()) {
            return;
        }

        bossbar.setSpawned(false);

        NMS.sendPacket(player, bossbar.getDespawnPacket());
    }

    @Override
    public void onUpdateLocation(Player player, Location location, Location location1, MovementPacketWrapper movementPacketWrapper) {

        if (!hasBossbar(player)) {
            return;
        }

        updateLocation(player, location);
    }

    @Override
    public void onUpdateRotation(Player player, Location location, Location location1, MovementPacketWrapper movementPacketWrapper) {

        if (!hasBossbar(player)) {
            return;
        }

        updateLocation(player, location);
    }

    public void handleTeleport(Player player) {
        Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, () -> {

            updateBossbar(player);
            updateLocation(player, player.getLocation());

        }, 2);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerQuit(PlayerQuitEvent event) {
        clearBossbar(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerKick(PlayerKickEvent event) {
        clearBossbar(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        handleTeleport(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        handleTeleport(event.getPlayer());
    }

    private Bossbar handleBossbar() {
        return handleBossbar(ChatColor.BOLD + "");
    }

    private Bossbar handleBossbar(String message) {
        return new CraftWitherBossbar(message, null).setMessage(message).setPercentage((float) 1.0);
    }
}
