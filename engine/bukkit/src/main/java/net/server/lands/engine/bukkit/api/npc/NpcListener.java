package net.server.lands.engine.bukkit.api.npc;

import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.npc.touch.TouchType;
import net.server.lands.engine.bukkit.api.npc.touch.Touch;
import net.server.lands.engine.bukkit.api.npc.list.client.NpcClient;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.SyncUpdateEvent;
import net.server.lands.engine.bukkit.service.manager.list.NpcManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.util.Vector;

import java.util.List;

public class NpcListener implements Listener {

    private final NpcManager manager;

    public NpcListener() {
        manager = BukkitEngine.getManager().getNpc();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onUpdate(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player != null)
                    updatePlayer(player);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChangedWorld(PlayerChangedWorldEvent event) {
        updatePlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoinedPlayer(PlayerJoinEvent event) {
        updatePlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuitedPlayer(PlayerQuitEvent event) {
        manager.removeClients(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteractedPlayer(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof LivingEntity clicked) {

            Npc npc = manager.getNPC(clicked.getEntityId());

            if (npc != null) {
                event.setCancelled(true);

                Touch action = npc.getTouch();

                if (action != null)
                    action.handle(event.getPlayer(), TouchType.RIGHT);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMoveToNpc(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        Location playerLocation = player.getLocation();

        for (Npc npc : manager.getNPCs()) {
            if (!npc.isSpawned() || !player.inWorld(npc.getWorld()) || npc.isContact()) continue;

            Location npcLocation = npc.getLocation();

            if (playerLocation.distance(npcLocation) < 1) {
                Vector push = new Vector(playerLocation.getX() - npcLocation.getX(), playerLocation.getY() - npcLocation.getY(),
                        playerLocation.getZ() - npcLocation.getZ()).normalize();

                player.setVelocity(push.multiply(0.4));

                player.playSound(Sound.PISTON_EXTEND, 1, 1);
            }
        }
    }

    @EventHandler
    public void onWorldUnload(WorldUnloadEvent event) {
        World world = event.getWorld();

        manager.getNPCs().stream()
                .filter(npc -> npc.getWorld().equals(world))
                .forEach(Npc::destroy);
    }

    private void updatePlayer(Player viewer) {
        for (Npc npc : manager.getNPCs()) {
            if (!npc.isSpawned()) continue;

            if (!viewer.inWorld(npc.getWorld()) || (npc instanceof NpcClient && !((NpcClient) npc).getReceiver().equals(viewer)))
                npc.getViewers().remove(viewer);
            else if (!manager.canSpawn(viewer.getLocation(), npc.getLocation())) {
                npc.despawnTo(viewer);
            } else
                npc.spawnTo(viewer);
        }
    }
}