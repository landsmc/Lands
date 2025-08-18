package br.lands.dev.hub.listener;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.group.AccountGroupChangeMessage;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import br.lands.dev.engine.bukkit.event.list.account.objects.AccountGroupChangeEvent;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;
import br.lands.dev.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.host.Host;
import br.lands.dev.hub.user.User;
import br.lands.dev.hub.util.Visibility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

public class ServerListener implements Listener {

    private final Architect architect = Hub.getLoader().getArchitect();

    @EventHandler
    public void onSidebarUpdate(AsyncUpdateEvent event) {

        if (event.isType(UpdateType.TICK)) {

            if (event.getTicks() % 41 == 0)
                for (Host host : Hub.getHostService().getHostList())
                    architect.handleSlimeEffects(host.getWorld());
        }

        if (event.isType(UpdateType.SECOND)) {
            for (Player player : Bukkit.getOnlinePlayers())
                Visibility.handlePulse(player);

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

                sidebar.updateRow("players", "Jogadores: §a" + Engine.getServerData().getOnlinePlayers());
            }
        }
    }

    @EventHandler
    public void onProfileGroupChange(AccountGroupChangeEvent event) {
        Account account = event.getAccount();

        User user = (User) User.of(account.getId());

        Group group = event.isChange(AccountGroupChangeMessage.ChangeType.ASSIGNMENT) ? event.getGroup() : account.getGroup();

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

        if (down.equals(Material.SLIME_BLOCK)) {
            player.setVelocity(architect.getSlimeJump(location.getDirection()));
            player.playSound(player.getLocation(), Sound.FIREWORK_LAUNCH, 2, 1);
        }
    }

    @EventHandler
    public void onPlayerVoid(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (event.isCause(EntityDamageEvent.DamageCause.VOID)) {
            User user = (User) User.of(player.getUniqueId());
            if (user == null) return;

            Host host = user.getHost();
            if (host != null)
                player.teleport(architect.getSpawn(host.getWorld()));
        }
    }

    @EventHandler
    public void onPlayersVisibility(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (event.hasItem() && event.getAction().name().contains("RIGHT")) {

            ItemStack item = event.getItem();

            if (item != null && item.getType().equals(Material.INK_SACK)) {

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

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {
        event.setCancelled(true);
    }
}
