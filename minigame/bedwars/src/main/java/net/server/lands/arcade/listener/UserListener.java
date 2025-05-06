package net.server.lands.arcade.listener;

import net.server.lands.arcade.BedWars;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.backend.data.list.server.RouteData;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.metadata.route.Route;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

import java.util.UUID;

public class UserListener implements Listener {

    private final RouteData data = Engine.getRouteData();

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() == AsyncPlayerPreLoginEvent.Result.ALLOWED) {

            UUID id = event.getUniqueId();

            Route route = data.get(id);

            if (route == null || !route.hasArcade()) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ROUTE_INVALID_MESSAGE);
                return;
            }

            data.delete(id);

            ArcadeRoute arcadeRoute = route.getArcade();

            Arcade arcade = (Arcade) BedWars.getManager().getArcade().read(arcadeRoute.getArcade());

            if (arcade == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ARCADE_INVALID_MESSAGE);
                return;
            }

            Arena arena = (Arena) arcade.getArena(arcadeRoute);

            if (arena == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ROOM_INVALID_MESSAGE);
                return;
            }

            BedMember member = Engine.getBedData().of(id, true);

            if (member == null) {
                member = Engine.getBedData().save(new BedMember(id));

                if (member == null) {
                    event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
                    return;
                }
            }

            Engine.getMemberController().save(member);
            Engine.getBedData().cancelExpiration(id);

            new User(member, arena, arcadeRoute);
        }
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        if (!User.has(event.getPlayer().getUniqueId()))
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE + " (Ex0002)");
    }

    @EventHandler
    public void onPlayerSpawn(PlayerSpawnLocationEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user != null && user.hasArena()) {
            event.setSpawnLocation(user.getArena().getLocation("spawn"));
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user != null)
            user.handle();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        exit(event.getPlayer());
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        exit(event.getPlayer());
    }

    protected void exit(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user != null)
            user.getArena().onQuit(player);

        Engine.getBedData().startExpiration(player.getUniqueId());
        Engine.getMemberController().remove(player.getUniqueId(), BedMember.class);
    }
}
