package net.server.lands.hub.listener;

import net.server.lands.engine.backend.data.list.member.list.HubData;
import net.server.lands.engine.profile.member.type.hub.HubMember;
import net.server.lands.engine.profile.metadata.route.Route;
import net.server.lands.hub.Hub;
import net.server.lands.hub.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class UserListener implements Listener {

    private final HubData data = Engine.getHubData();

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!event.getLoginResult().equals(AsyncPlayerPreLoginEvent.Result.ALLOWED)) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        // Iniciar Hub Member
        HubMember member = data.of(event.getUniqueId(), true);

        if (member == null) {
            member = data.save(new HubMember(event.getUniqueId()));

            if (member == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE + " (Ex0002)");
                return;
            }
        }

        Engine.getMemberController().save(member);

        new User(member);
    }

    @EventHandler
    public void onPlayerSpawnLocation(PlayerSpawnLocationEvent event) {
        Player player = event.getPlayer();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        Location spawn = Hub.getLoader().getArchitect().getLocation("spawn");

        if (spawn != null && profile.isVip())
            spawn = spawn.clone().add(0, 3.8, 0);

        event.setSpawnLocation(spawn != null ? spawn : player.getWorld().getSpawnLocation());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        Profile profile = user.getProfile();

        profile.setRoute(Engine.getLocalServer());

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
}
