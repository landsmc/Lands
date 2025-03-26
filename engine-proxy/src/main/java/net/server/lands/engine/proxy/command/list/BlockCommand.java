package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.block.Block;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;

import java.util.ArrayList;
import java.util.List;

public class BlockCommand implements CommandInheritor {

    @Completer(name = "block")
    public List<String> blockCompleter(ProxyCommandContext context) {
        List<String> list = new ArrayList<>(),
                subCommands = context.getSubCommands(),
                names = context.getPlayersNames();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String search = args[0].toLowerCase();

            for (String subCommand : subCommands) {
                if (subCommand.toLowerCase().startsWith(search))
                    list.add(subCommand);
            }

            for (String name : names) {
                if (name.toLowerCase().startsWith(search))
                    list.add(name);
            }

        } else {
            list.addAll(subCommands);
            list.addAll(names);
        }

        return list;
    }

    @Command(name = "block", aliases = {"bloquear"})
    public void block(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            profile.send("§cUso do" + label + ":",
                    "§c* " + label + " (jogador)",
                    "§c* " + label + " list");
            return;
        }

        if (args[0].equalsIgnoreCase("list")) {
            StringBuilder info = new StringBuilder("§aUsuários bloqueados: ");

            int index = 1;
            boolean end = false;
            for (Block block : profile.getBlocks()) {
                if (index >= profile.getBlocks().size()) end = true;

                info.append("§f").append(block.getName()).append(end ? "." : ", ");

                index++;
            }

            profile.send(info.toString());
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        if (profile.equals(target)) {
            profile.send(SAME_SENDER);
            return;
        }

        if (profile.hasBlock(target.getId())) {
            profile.removeBlock(target.getId());

            profile.send("§cVocê desbloqueou o jogador " + target.getNickname() + ".");
        } else {
            profile.addBlock(target.getId());

            profile.send("§aVocê bloqueou o jogador " + target.getNickname() + ".");
        }
    }
}
