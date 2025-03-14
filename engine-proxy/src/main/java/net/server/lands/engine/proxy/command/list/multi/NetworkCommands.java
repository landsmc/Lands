package net.server.lands.engine.proxy.command.list.multi;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerStyle;
import net.server.lands.engine.server.enums.ServerType;

import java.util.ArrayList;
import java.util.List;

public class NetworkCommands implements CommandInheritor {

    @Command(name = "lobby", aliases = {"l", "hub"})
    public void lobby(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (profile.inServer(ServerType.HUB)) {
            profile.send("§cVocê já está conectado no Lobby Principal!");
            return;
        }

        Server hub = Engine.getServerData().of(profile.getServerLobby());

        if (hub == null || hub.getServerInfo() == null || hub.isDead()) {
            profile.send("§cNão foi possível encontrar um lobby para você se conectar.");
            return;
        }

        profile.redirectTo(hub.getType());
    }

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

    @Completer(name = "play", subCommands = {"jogar"})
    public List<String> playCompleter(ProxyCommandContext context) {
        List<String> list = new ArrayList<>();

        List<String> names = getModesNamesToPlay();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String search = args[0].toLowerCase();

            for (String name : names) {
                if (name.toLowerCase().startsWith(search))
                    list.add(name);
            }

        } else
            list.addAll(names);

        return list;
    }

    protected List<String> getModesNamesToPlay() {
        List<String> names = new ArrayList<>();

        for (ServerType server : ServerType.list(false)) {
            if (server == ServerType.PROXY || server == ServerType.HUB || server == ServerType.AUTH) continue;

            names.add(server.getName().toLowerCase());

            if (server.isStyle(ServerStyle.ARCADE_GAMES)) {
                ServerType real = server.getRealServer();

                List<ArcadeType> arcades = ArcadeType.fromServer(real != null ? real : server);

                System.out.println("Arcades de " + (real != null ? real.name() : server.name()));
                System.out.println(arcades);

                for (ArcadeType arcade : arcades)
                    names.add(arcade.getName().toLowerCase());

            }
        }

        if (!names.isEmpty() && names.size() > 20)
            names = names.subList(0, 20);

        System.out.println("Nomes: " + names);

        return names;
    }
}
