package net.server.lands.arcade.listener;

import net.server.lands.arcade.PvP;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.UserProvider;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.backend.data.list.server.RouteData;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.metadata.route.Route;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

import java.util.UUID;

public class SearchListener implements Listener {

    private final RouteData routeData;

    public SearchListener() {
        this.routeData = Engine.getRouteData();
    }

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() == AsyncPlayerPreLoginEvent.Result.ALLOWED) {

            UUID id = event.getUniqueId();

            Route route = routeData.get(id);

            if (route == null || !route.hasArcade()) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ROUTE_INVALID_MESSAGE);
                return;
            }

            routeData.delete(id);

            ArcadeRoute arcadeRoute = route.getArcade();

            Arcade arcade = (Arcade) PvP.getManager().getArcade().read(arcadeRoute.getArcade());

            if (arcade == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ARCADE_INVALID_MESSAGE);
                return;
            }

            Arena arena = (Arena) arcade.getArena(arcadeRoute);

            if (arena == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ROOM_INVALID_MESSAGE);
                return;
            }

            // Carregando dados da conta Arcade
            PvPMember member = Engine.getPvpData().of(id, true);

            if (member == null) {
                member = Engine.getPvpData().save(new PvPMember(id));

                if (member == null) {
                    event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
                    return;
                }
            }

            Engine.getMemberController().save(member);
            Engine.getPvpData().cancelExpiration(id);

            // Instanciando usuário customizado
            UserProvider.handle(arcade, member, arena);
        }
    }

    @EventHandler
    public void login(PlayerLoginEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user == null || user.getArena() == null)
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE + " (Invalid user/arena)");
    }

    @EventHandler
    public void spawn(PlayerSpawnLocationEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        event.setSpawnLocation(user.getArena().getLocation("spawn"));
    }

    @EventHandler
    public void join(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user != null)
            user.handle();
    }

    @EventHandler
    public void quit(PlayerQuitEvent event) {
        exit(event.getPlayer());
    }

    @EventHandler
    public void kick(PlayerKickEvent event) {
        exit(event.getPlayer());
    }

    protected void exit(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user != null)
            user.getArena().onQuit(player);

        Engine.getPvpData().startExpiration(player.getUniqueId());
        Engine.getMemberController().remove(player.getUniqueId(), PvPMember.class);
    }
}
