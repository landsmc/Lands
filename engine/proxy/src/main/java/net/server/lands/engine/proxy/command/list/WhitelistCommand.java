package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.CommandSender;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.whitelist.ServerWhitelist;

import java.util.Set;

public class WhitelistCommand implements CommandInheritor {

    @Command(name = "whitelist", aliases = {"wl"}, group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void whitelist(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length <= 1) {
            sender.send("§cUso do " + label + ":",
                    "§c* " + label + " <server> stats - §eAltere o estado da whitelist.",
                    "§c* " + label + " <server> group - §eAltere os grupos da whitelist.",
                    "§c* " + label + " <server> player - §eAltere os jogadores da whitelist.");
            return;
        }

        Server server = Engine.getServerData().fromNameOrId(args[0]);

        if (server == null) {
            sender.send(String.format(Constant.SERVER_NOT_FOUND_MESSAGE, args[0]));
            return;
        }

        ServerWhitelist whitelist = server.getWhitelist();

        switch (args[1].toLowerCase()) {
            case "stats": {
                whitelist.setEnabled(!whitelist.isEnabled());

                sender.send(whitelist.isEnabled()
                        ? "§aA whitelist do servidor '" + server.getNameAndId() + "' foi ativada."
                        : "§cA whitelist do servidor '" + server.getNameAndId() + "' foi desativada.");

                server.update();
                break;
            }

            case "group": {
                if (args.length == 2) {
                    sender.send("§cUso do " + label + " group:",
                            "§c* " + label + " <server> group add <tipo>",
                            "§c* " + label + " <server> group remove <tipo>",
                            "§c* " + label + " <server> group list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " <server> group add <tipo>.");
                            return;
                        }

                        GroupType group = GroupType.fromName(args[3]);

                        if (group == null) {
                            sender.send("§cO grupo '" + args[3] + "' não foi encontrado.");
                            return;
                        }

                        if (whitelist.hasGroup(group)) {
                            sender.send("§cO grupo '" + group.getName() + "' está na whitelist.");
                            return;
                        }

                        whitelist.getGroups().add(group);
                        server.update();

                        sender.send("§aO grupo '" + group.getName() + "' foi adicionado na whitelist.");
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " <server> group remove <tipo>.");
                            return;
                        }

                        GroupType group = GroupType.fromName(args[3]);

                        if (group == null) {
                            sender.send("§cO grupo '" + args[3] + "' não foi encontrado.");
                            return;
                        }

                        if (!whitelist.hasGroup(group)) {
                            sender.send("§cO grupo '" + group.getName() + "' não está na whitelist.");
                            return;
                        }

                        whitelist.getGroups().remove(group);
                        server.update();

                        sender.send("§cO grupo '" + group.getName() + "' foi removido da whitelist.");
                        break;
                    }

                    case "list": {
                        Set<GroupType> groups = whitelist.getGroups();

                        if (groups.isEmpty()) {
                            sender.send("§cNão há grupos na whitelist.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aGrupos (§f" + groups.size() + "§a): ");

                        int index = 1;
                        boolean end = false;
                        for (GroupType group : groups) {
                            if (index >= groups.size())
                                end = true;

                            builder.append("§f")
                                    .append(group.getName())
                                    .append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }

                    default: {
                        sender.send("§cUso do " + label + " group:",
                                "§c* " + label + " <server> group add <type>",
                                "§c* " + label + " <server> group remove <type>",
                                "§c* " + label + " <server> group list");
                        break;
                    }
                }
                break;
            }

            case "player": {
                if (args.length == 2) {
                    sender.send("§cUso do " + label + " player:",
                            "§c* " + label + " <server> player add <nome>",
                            "§c* " + label + " <server> player remove <nome>",
                            "§c* " + label + " <server> player list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " <server> player add <nome>.");
                            return;
                        }

                        String name = args[3];

                        if (whitelist.hasPlayer(name)) {
                            sender.send("§cO jogador '" + name + "' está na whitelist.");
                            return;
                        }

                        whitelist.getPlayers().add(name.toLowerCase());
                        server.update();

                        sender.send("§aO jogador '" + name + "' foi adicionado na whitelist.");
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " <server> player remove <nome>.");
                            return;
                        }

                        String name = args[3];

                        if (!whitelist.hasPlayer(name)) {
                            sender.send("§cO jogador '" + name + "' não está na whitelist.");
                            return;
                        }

                        whitelist.getPlayers().remove(name.toLowerCase());
                        server.update();

                        sender.send("§cO jogador '" + name + "' foi removido da whitelist.");
                        break;
                    }

                    case "list": {
                        Set<String> players = whitelist.getPlayers();

                        if (players.isEmpty()) {
                            sender.send("§cNão há jogadores na whitelist.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aJogadores (§f" + players.size() + "§a): ");

                        int index = 1;
                        boolean end = false;
                        for (String name : players) {
                            if (index >= players.size())
                                end = true;

                            builder.append("§f")
                                    .append(name)
                                    .append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }

                    default: {
                        sender.send("§cUso do " + label + " player:",
                                "§c* " + label + " <server> player add <type>",
                                "§c* " + label + " <server> player remove <type>",
                                "§c* " + label + " <server> player list");
                        break;
                    }
                }
                break;
            }

            default: {
                sender.send("§cUso do " + label + ":",
                        "§c* " + label + " <server> stats - §eAltere o estado da whitelist.",
                        "§c* " + label + " <server> group - §eAltere os grupos da whitelist.",
                        "§c* " + label + " <server> player - §eAltere os jogadores da whitelist.");
                break;
            }
        }


    }
}
