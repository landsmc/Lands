package net.server.lands.engine.proxy.command.list.multi;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.route.ProfileRouteArcadeSendMessage;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;

import java.util.List;

public class NetworkCommands implements CommandInheritor {

    @Completer(name = "go", subCommands = {"ir"}, group = GroupType.TRIAL)
    public List<String> goCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Completer(name = "spec", subCommands = {"espectar"}, group = GroupType.PRO)
    public List<String> specCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Command(name = "go", aliases = {"ir"}, onlyStaffer = true)
    public void go(ProxyCommandContext context) {
        handleRedirect(context, PlayerState.VANISH);
    }

    @Command(name = "spec", aliases = {"espectar"}, group = GroupType.PRO)
    public void spectator(ProxyCommandContext context) {
        handleRedirect(context, PlayerState.SPECTATOR);
    }

    protected void handleRedirect(ProxyCommandContext context, PlayerState state) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getLabel() + " <jogador>.");
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null || !Engine.getExecutor().isOnlinePlayer(profile.getId())) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        if (profile.equals(target)) {
            profile.send(SAME_SENDER);
            return;
        }

        Server server = target.getServer();

        if (server.isType(ServerType.PROXY) || server.isType(ServerType.AUTH)) {
            profile.send("§cVocê não pode ir até este jogador no momento.");
            return;
        }

        // Se o jogador estiver em partida, mandar para lá
        if (server.isArcade()) {

            if (!target.inMatch()) {
                profile.send("§c" + target.getNickname() + " não está jogando nenhuma partida.");
                return;
            }

            ArcadeRoute origin = target.getArcadeRoute();

            if (profile.inArcade(origin)) {
                profile.send("§cVocê já está conectado nesta sala!");
                return;
            }

            profile.send("§aEnviando...");

            ArcadeRoute route = ArcadeRoute.builder()
                    .arcade(origin.getArcade())
                    .slot(origin.getSlot())
                    .arenaId(origin.getArenaId())
                    .mapId(origin.getMapId())
                    .state(state)
                    .build();

            // Está no mesmo servidor, enviar para a sala dele
            if (profile.inServer(server.getType())) {
                new ProfileRouteArcadeSendMessage(profile.getId(), route).submit();
            } else {
                profile.buildRedirect(target.getId());

                profile.redirectTo(route);
            }

        } else {
            profile.send("§aEnviando...");

            profile.buildRedirect(target.getId());

            profile.redirectTo(server.getType());
        }
    }
}
