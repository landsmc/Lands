package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.BedWars;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.data.list.server.RouteData;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerVanishEnterEvent;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerVanishQuitEvent;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.account.metadata.route.Route;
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

    @EventHandler
    public void onPlayerVanishEnter(PlayerVanishEnterEvent event) {
        Player player = event.getPlayer();
        User user = (User) User.of(player.getUniqueId());
        if (user == null) return;

        Arena arena = user.getArena();
        if (arena == null) return;

        Team team = user.getTeam();
        user.setState(PlayerState.VANISH);
        if (arena.isState(RoomState.WAITING))
            arena.send((team != null ? team.getColor() : user.getAccount().getTag().getColor()) + player.getName() + "§e saiu da sala. (§b%s§e/§b%s§e)".formatted(
                    arena.getTotalPlayers(), arena.getMaxPlayers()
            ));

        arena.getArcade().handleHotbar(user);
    }

    @EventHandler
    public void onPlayerVanishQuit(PlayerVanishQuitEvent event) {
        Player player = event.getPlayer();
        User user = (User) User.of(player.getUniqueId());
        if (user == null) return;

        Arena arena = user.getArena();
        if (arena == null) return;

        user.setState(arena.isState(RoomState.WAITING) && arena.getPlayers().size() < arena.getMaxPlayers() ? PlayerState.PLAYING : PlayerState.SPECTATOR);
        if (user.isState(PlayerState.PLAYING))
            arena.send(user.getAccount().getTag().getColor() + user.getAccount().getNickname()
                    + "§e entrou na sala. (§b" + arena.getTotalPlayers() + "§e/§b" + arena.getMaxPlayers() + "§e)");

        arena.getArcade().handleHotbar(user);
    }
}
