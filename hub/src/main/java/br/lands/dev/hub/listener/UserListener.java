package br.lands.dev.hub.listener;

import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.backend.data.list.member.list.HubData;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.host.Host;
import br.lands.dev.hub.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;
import redis.clients.jedis.Jedis;

public class UserListener implements Listener {

    private final HubData data = Engine.getHubData();

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!event.getLoginResult().equals(AsyncPlayerPreLoginEvent.Result.ALLOWED)) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        HubMember member = data.of(event.getUniqueId(), true);

        if (member == null) {
            member = data.save(new HubMember(event.getUniqueId()));

            if (member == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE + " (Ex0002)");
                return;
            }
        }

        Engine.getMemberController().save(member);

        try (Jedis redis = Engine.getRedis().getResource()) {

            String route = redis.get("route:" + event.getUniqueId().toString());

            User user = new User(member);

            user.setRouteBuilder(route == null ? ArcadeRoute.builder()
                    .arcade(ArcadeType.NONE)
                    .mapId(-1).build() : Engine.getGson().fromJson(route, ArcadeRoute.class));

            if (redis.exists(route))
                redis.del(route);
        } catch (Exception ex) {

            ex.printStackTrace();

            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, ChatColor.RED + "§cNenhuma sala encontrada.");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerSpawn(final PlayerSpawnLocationEvent event) {
        Player player = event.getPlayer();
        player.setTicksLived(1);
        User user = (User) User.of(player.getUniqueId());
        if (user == null) {
            player.kickPlayer(ChatColor.RED + "Nenhum lobby disponível no momento. Tente novamente mais tarde. (0x)");
            return;
        }

        Account account = user.getAccount();
        Host host = user.getHost();
        if (host == null)
            defineHost(player, user);

        if (host == null) {
            player.kickPlayer(ChatColor.RED + "Nenhum lobby disponível no momento. Tente novamente mais tarde. (1x)");
            return;
        }

        Location spawn = Hub.getLoader().getArchitect().getLocation(host.getWorld(), "spawn");

        if (spawn != null && account.isVip())
            spawn = spawn.clone().add(0, 3.8, 0);

        event.setSpawnLocation(spawn != null ? spawn : player.getWorld().getSpawnLocation());
    }

//    @EventHandler
//    public void onPlayerSpawnLocation(PlayerSpawnLocationEvent event) {
//        Player player = event.getPlayer();
//
//        Account account = Engine.getAccountController().of(player.getUniqueId());
//
//        Location spawn = Hub.getLoader().getArchitect().getLocation("spawn");
//
//        if (spawn != null && account.isVip())
//            spawn = spawn.clone().add(0, 3.8, 0);
//
//        event.setSpawnLocation(spawn != null ? spawn : player.getWorld().getSpawnLocation());
//    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        Host host = user.getHost();
        if (host == null)
            defineHost(player, user);

        user.handle();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Hub.getLoader().getArchitect().quit(event.getPlayer());
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        Hub.getLoader().getArchitect().quit(event.getPlayer());
    }

    protected void defineHost(Player player, User user) {
        ArcadeRoute route = user.getRouteBuilder();
        Host host = Hub.getHostService().getHost(route.getMapId());
        if (host == null) {
            host = Hub.getHostService().getBestHost().orElse(null);
            if (host == null) {
                Bukkit.getScheduler().runTask(Hub.getInstance(), () -> player.kickPlayer(ChatColor.RED + "Nenhum lobby disponível no momento. Tente novamente mais tarde."));
                return;
            }
        }

        user.setHost(host);
    }
}