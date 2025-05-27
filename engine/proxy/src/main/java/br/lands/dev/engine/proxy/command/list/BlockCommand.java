package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.block.Block;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;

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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            account.send("§cUso do" + label + ":",
                    "§c* " + label + " (jogador)",
                    "§c* " + label + " list");
            return;
        }

        if (args[0].equalsIgnoreCase("list")) {
            StringBuilder info = new StringBuilder("§aUsuários bloqueados: ");

            int index = 1;
            boolean end = false;
            for (Block block : account.getBlocks()) {
                if (index >= account.getBlocks().size()) end = true;

                info.append("§f").append(block.getName()).append(end ? "." : ", ");

                index++;
            }

            account.send(info.toString());
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (account.equals(target)) {
            account.send(SAME_SENDER);
            return;
        }

        if (account.hasBlock(target.getId())) {
            account.removeBlock(target.getId());

            account.send("§cVocê desbloqueou o jogador " + target.getNickname() + ".");
        } else {
            account.addBlock(target.getId());

            account.send("§aVocê bloqueou o jogador " + target.getNickname() + ".");
        }
    }
}
