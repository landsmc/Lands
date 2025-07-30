package br.lands.dev.engine.proxy.command.list.multi;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.route.AccountRouteArcadeSendMessage;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.enums.ServerType;

import java.util.List;

public class NetworkCommands implements CommandInheritor {

    @Completer(name = "go", subCommands = {"ir"}, group = GroupType.TRIAL)
    public List<String> goCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Completer(name = "spec", subCommands = {"espectar"}, group = GroupType.APEX)
    public List<String> specCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Command(name = "go", aliases = {"ir"}, onlyStaffer = true)
    public void go(ProxyCommandContext context) {
        handleRedirect(context, PlayerState.VANISH);
    }

    @Command(name = "spec", aliases = {"espectar"}, group = GroupType.APEX)
    public void spectator(ProxyCommandContext context) {
        handleRedirect(context, PlayerState.SPECTATOR);
    }

    protected void handleRedirect(ProxyCommandContext context, PlayerState state) {
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " <jogador>.");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null || !Engine.getExecutor().isOnlinePlayer(account.getId())) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (account.equals(target)) {
            account.send(SAME_SENDER);
            return;
        }

        Server server = target.getServer();

        if (server.isType(ServerType.PROXY) || server.isType(ServerType.AUTH)) {
            account.send("§cVocê não pode ir até este jogador no momento.");
            return;
        }

        // Se o jogador estiver em partida, mandar para lá
        if (server.isArcade()) {

            if (!target.inMatch()) {
                account.send("§c" + target.getNickname() + " não está jogando nenhuma partida.");
                return;
            }

            ArcadeRoute origin = target.getArcadeRoute();

            if (account.inArcade(origin)) {
                account.send("§cVocê já está conectado nesta sala!");
                return;
            }

            account.send("§aEnviando...");

            ArcadeRoute route = ArcadeRoute.builder()
                    .arcade(origin.getArcade())
                    .slot(origin.getSlot())
                    .arenaId(origin.getArenaId())
                    .mapId(origin.getMapId())
                    .state(state)
                    .build();

            // Está no mesmo servidor, enviar para a sala dele
            if (account.inServer(server.getType())) {
                new AccountRouteArcadeSendMessage(account.getId(), route).submit();
            } else {
                account.buildRedirect(target.getId());

                account.redirectTo(route);
            }

        } else {
            account.send("§aEnviando...");

            account.buildRedirect(target.getId());

            account.redirectTo(server.getType());
        }
    }
}
