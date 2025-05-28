package br.lands.dev.engine.proxy.command.list.multi;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.toggle.Toggle;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.proxy.service.config.ConfigHandler;
import br.lands.dev.engine.util.Util;

import java.util.Comparator;
import java.util.List;

public class ModeratorCommands implements CommandInheritor {

    @Command(name = "reloadconfig", aliases = {"rlc"}, group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void reloadConfig(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        if (ConfigHandler.reload())
            sender.send("§aA configuração foi reiniciada com sucesso.");
        else
            sender.send("§cNão foi possível reiniciar a configuração do servidor.");
    }

    @Command(
            name = "playerfinder",
            aliases = {"pf"},
            group = GroupType.MOD,
            onlyPlayer = false
    )
    public void playerFinder(ProxyCommandContext context) {

        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getLabel() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        List<Account> accountsSameAddress = Engine.getAccountData().getAlternatives(target.getAddress());

        if (accountsSameAddress.isEmpty()) {
            sender.send("§cEste jogador não possui contas alternativas.");
            return;
        }

        StringBuilder message = new StringBuilder("§aContas alternativas: ");

        int index = 1;
        boolean end = false;
        for (Account account : accountsSameAddress) {

            if (index >= accountsSameAddress.size())
                end = true;

            message.append((account.hasPunishment(PunishmentCategory.BAN) ? "§c" : "§f"))
                    .append(account.getName())
                    .append("§f")
                    .append(end ? "." : ", ");

            index++;
        }

        sender.send(message.toString());
    }

    @Command(name = "sclist", aliases = {"stafflist"}, group = GroupType.ADMIN, runAsync = true, onlyPlayer = false)
    public void staffList(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        List<Account> staffers = Engine.getAccountData().filteredList(Account::isStaffer);

        if (context.hasFlag(args, "-o"))
            staffers = staffers.stream().filter(Account::isOnline).toList();

        staffers = staffers.stream().sorted(Comparator.comparingInt(staffer -> staffer.getGroup().getType().ordinal())).toList();

        StringBuilder message = new StringBuilder("§aLista de staffers: ");

        for (Account staffer : staffers) {
            Group group = staffer.getGroup();

            message.append("\n")
                    .append("§7- ")
                    .append(group.getColoredName().toUpperCase())
                    .append(" ")
                    .append(staffer.getName());
        }

        sender.send(message.toString());
    }

    @Command(name = "broadcast", aliases = {"bc"}, group = GroupType.ADMIN, onlyPlayer = false)
    public void broadcast(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getLabel() + " (mensagem).");
            return;
        }

        String message = context.getMessage(0, args);

        Engine.getAccountController().send(Constant.SERVER_PREFIX + "§f" + Util.color(message));
    }

    @Command(name = "staffchat", aliases = {"sc"}, onlyStaffer = true)
    public void staffChat(ProxyCommandContext context) {
        Account account = context.getAccount();

        Toggle toggle = account.getToggle();

        toggle.setStaffChatEnabled(!toggle.isStaffChatEnabled());

        if (toggle.isStaffChatEnabled() && !toggle.isStaffChatMessagesEnabled())
            toggle.setStaffChatMessagesEnabled(true);

        account.updateToggle(toggle);

        account.send(toggle.isStaffChatEnabled()
                ? "§aVocê entrou no canal da staff."
                : "§cVocê saiu do canal da staff.");
    }
}
