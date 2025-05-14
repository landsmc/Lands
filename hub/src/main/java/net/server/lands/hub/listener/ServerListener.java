package net.server.lands.hub.listener;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileGroupChangeEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.Hub;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.user.User;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

public class ServerListener implements Listener {

    private final Architect architect = Hub.getLoader().getArchitect();

    @EventHandler
    public void onSidebarUpdate(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {

            ServerType realServer = architect.getServer().getRealServer();

            if (realServer != null) {
                for (ArcadeType arcade : ArcadeType.list(type -> type.getServer().equals(realServer))) {
                    HologramServer hologram = BukkitEngine.getManager().getHologram().getServer(arcade.id());

                    if (hologram != null) {
                        int onlinePlayers = Engine.getArcadeData().getCurrentPlayers(arcade, RoomType.CASUAL);

                        hologram.setText(hologram.getRows().size() - 1, "§e" + Util.formatNumber(onlinePlayers) + " jogando.");
                    }
                }
            }

            // Atualizar hologramas de servidores
            for (ServerType server : ServerType.list()) {
                HologramServer hologram = BukkitEngine.getManager().getHologram().getServer(server.name().toLowerCase());

                if (hologram != null) {
                    int onlinePlayers = Engine.getServerData().getOnlinePlayers(server)
                                        + (server.isLobby() && server.getRealServer() != null ? Engine.getServerData().getOnlinePlayers(server.getRealServer()) : 0);

                    hologram.setText(hologram.getRows().size() - 1, "§e" + Util.formatNumber(onlinePlayers) + " jogando.");
                }
            }

            for (Sidebar sidebar : BukkitEngine.getManager().getSidebar().list()) {
                if (sidebar == null || sidebar.getOwner() == null) continue;

                sidebar.updateRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());
            }
        }
    }

    @EventHandler
    public void onProfileGroupChange(ProfileGroupChangeEvent event) {
        Profile profile = event.getProfile();

        User user = (User) User.of(profile.getId());

        Group group = event.isChange(ProfileGroupChangeMessage.ChangeType.ASSIGNMENT) ? event.getGroup() : profile.getGroup();

        if (user != null && event.isRefresh())
            user.getSidebar().updateRow("rank", "Rank: " + group.getColoredName());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerChat(PlayerChatEvent event) {
        architect.chat(event.getSender(), event.getMessage());
    }

    @EventHandler
    public void onSlimeJump(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        Location location = player.getLocation();

        Material down = location.subtract(0.0, 1.0, 0.0).getBlock().getType();

        if (down.isType(Material.SLIME_BLOCK)) {
            player.setVelocity(architect.getSlimeJump(location.getDirection()));

            player.playSound(Sound.FIREWORK_LAUNCH, 2, 1);
        }
    }

    @EventHandler
    public void onPlayerVoid(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (event.isCause(EntityDamageEvent.DamageCause.VOID))
            player.teleport(architect.getSpawn());
    }

    @EventHandler
    public void onPlayersVisibility(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (event.hasItem() && event.getAction().name().contains("RIGHT")) {

            ItemStack item = event.getItem();

            if (item != null && item.isType(Material.INK_SACK)) {

                user.setVisiblePlayers(!user.isVisiblePlayers());

                if (user.isVisiblePlayers())
                    Bukkit.getOnlinePlayers().forEach(player::showPlayer);
                else
                    Bukkit.getOnlinePlayers().forEach(player::hidePlayer);

                player.setItemInHand(Item.of(Material.INK_SACK, user.isVisiblePlayers() ? 10 : 8,
                        "§fJogadores: " + (user.isVisiblePlayers() ? "§aVisíveis" : "§cInvisíveis")));

                player.updateInventory();
            }
        }
    }
}
