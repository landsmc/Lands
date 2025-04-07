package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.enums.ServerStyle;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.list.cooldown.CooldownType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PlayCommand implements CommandInheritor {

    @Command(name = "play", aliases = {"jogar"})
    public void play(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        List<String> modesToPlay = getModesNamesToPlay();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " <servidor>");

            if (!modesToPlay.isEmpty()) {
                StringBuilder modeBuilder = new StringBuilder();

                modesToPlay.forEach(mode -> modeBuilder.append("§c* ").append(label).append(" ").append(mode).append("\n"));

                profile.send(modeBuilder.toString());
            }

            return;
        }

        if (profile.hasCooldown(CooldownType.PLAY_GAME)) {
            profile.send("§cAguarde " + profile.getCooldownTime(CooldownType.PLAY_GAME) + " para selecionar um jogo novamente.");
            return;
        }

        profile.setCooldown(CooldownType.PLAY_GAME, TimeUnit.SECONDS.toMillis(3));

        ServerType server = ServerType.fromName(args[0]);

        if (server != null) {

            if (profile.inServer(server)) {
                profile.send("§cVocê já está conectado neste servidor!");
                return;
            }

            profile.redirectTo(server.isStyle(ServerStyle.ARCADE_GAMES) ? server.getServerLobby() : server);
        } else {

            ArcadeType arcade = ArcadeType.fromName(args[0]);

            if (arcade != null) {

                if (profile.inArcade(arcade)) {
                    profile.send("§cVocê já está conectado neste jogo!");
                    return;
                }

                profile.redirectTo(arcade);
            } else {
                profile.send("§cO modo solicitado não foi encontrado.");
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
