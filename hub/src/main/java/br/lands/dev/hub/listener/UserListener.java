package br.lands.dev.hub.listener;

import br.lands.dev.engine.backend.data.list.member.list.HubData;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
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

        Account account = Engine.getAccountController().of(player.getUniqueId());

        Location spawn = Hub.getLoader().getArchitect().getLocation("spawn");

        if (spawn != null && account.isVip())
            spawn = spawn.clone().add(0, 3.8, 0);

        event.setSpawnLocation(spawn != null ? spawn : player.getWorld().getSpawnLocation());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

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
