package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.Practice;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.arcade.user.provider.UserProvider;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.data.list.server.RouteData;
import br.lands.dev.engine.member.type.practice.PracticeMember;
import br.lands.dev.engine.account.metadata.route.Route;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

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

            Arcade arcade = (Arcade) Practice.getManager().getArcade().read(arcadeRoute.getArcade());

            if (arcade == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ARCADE_INVALID_MESSAGE);
                return;
            }

            Arena arena = (Arena) arcade.getArena(arcadeRoute);

            if (arena == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ROOM_INVALID_MESSAGE);
                return;
            }

            PracticeMember member = Engine.getPracticeData().of(id, true);

            if (member == null) {
                member = Engine.getPracticeData().save(new PracticeMember(id));

                if (member == null) {
                    event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
                    return;
                }
            }

            Engine.getMemberController().save(member);
            Engine.getPracticeData().cancelExpiration(id);

            UserProvider.handle(arcade, member, arena, arcadeRoute.getState(), arcadeRoute);
        }
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        if (!User.has(event.getPlayer().getUniqueId()))
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE + " (Ex0002)");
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

        Engine.getPracticeData().startExpiration(player.getUniqueId());
        Engine.getMemberController().remove(player.getUniqueId(), PracticeMember.class);
    }
}
