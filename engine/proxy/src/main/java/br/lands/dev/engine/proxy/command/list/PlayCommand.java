package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.server.enums.ServerStyle;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.list.cooldown.CooldownType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PlayCommand implements CommandInheritor {

    @Command(name = "play", aliases = {"jogar"})
    public void play(ProxyCommandContext context) {
        Account account = context.getAccount();

        List<String> modesToPlay = getModesNamesToPlay();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            account.send("§cUso do " + label + ":",
                    "§c* " + label + " <servidor>");

            if (!modesToPlay.isEmpty()) {
                StringBuilder modeBuilder = new StringBuilder();

                modesToPlay.forEach(mode -> modeBuilder.append("§c* ").append(label).append(" ").append(mode).append("\n"));

                account.send(modeBuilder.toString());
            }

            return;
        }

        if (account.hasCooldown(CooldownType.PLAY_GAME)) {
            account.send("§cAguarde " + account.getCooldownTime(CooldownType.PLAY_GAME) + " para selecionar um jogo novamente.");
            return;
        }

        account.setCooldown(CooldownType.PLAY_GAME, TimeUnit.SECONDS.toMillis(3));

        ServerType server = ServerType.fromName(args[0]);

        if (server != null) {

            if (account.inServer(server)) {
                account.send("§cVocê já está conectado neste servidor!");
                return;
            }

            account.redirectTo(server.isStyle(ServerStyle.ARCADE_GAMES) ? server.getServerLobby() : server);
        } else {

            ArcadeType arcade = ArcadeType.fromName(args[0]);

            if (arcade != null) {

                if (account.inArcade(arcade)) {
                    account.send("§cVocê já está conectado neste jogo!");
                    return;
                }

                account.redirectTo(arcade);
            } else {
                account.send("§cO modo solicitado não foi encontrado.");
            }
        }
    }

    @Completer(name = "play")
    public List<String> playCompleter(ProxyCommandContext context) {
        List<String> names = getModesNamesToPlay();

        List<String> list = new ArrayList<>();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String name = args[0].toLowerCase();

            for (String game : names) {
                if (game.toLowerCase().startsWith(name))
                    list.add(game);
            }
        } else
            list.addAll(names);

        return list;
    }

    protected List<String> getModesNamesToPlay() {
        List<String> names = new ArrayList<>();

        for (ServerType server : ServerType.list(false)) {
            if (server == ServerType.PROXY || server == ServerType.HUB || server == ServerType.AUTH) continue;

            names.add(server.name().toLowerCase());

            ServerType real = server.getRealServer();

            if (server.isStyle(ServerStyle.ARCADE_GAMES) || (real != null && real.isStyle(ServerStyle.ARCADE_GAMES))) {
                List<ArcadeType> arcades = ArcadeType.fromServer(real != null ? real : server);

                if (!arcades.isEmpty() && arcades.size() > 5)
                    arcades = arcades.subList(0, 5);

                for (ArcadeType arcade : arcades)
                    names.add(arcade.name().toLowerCase());
            }
        }

        if (!names.isEmpty() && names.size() > 15)
            names = names.subList(0, 15);

        return names;
    }
}
