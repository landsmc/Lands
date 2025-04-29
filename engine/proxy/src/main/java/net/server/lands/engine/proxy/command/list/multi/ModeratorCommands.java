package net.server.lands.engine.proxy.command.list.multi;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.CommandSender;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.toggle.Toggle;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.proxy.service.config.ConfigHandler;
import net.server.lands.engine.util.Util;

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

    @Command(name = "sclist", aliases = {"stafflist"}, group = GroupType.ADMIN, runAsync = true, onlyPlayer = false)
    public void staffList(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        List<Profile> staffers = Engine.getProfileData().filteredList(Profile::isStaffer);

        if (context.hasFlag(args, "-o"))
            staffers = staffers.stream().filter(Profile::isOnline).toList();

        staffers = staffers.stream().sorted(Comparator.comparingInt(staffer -> staffer.getGroup().getType().ordinal())).toList();

        StringBuilder message = new StringBuilder("§aLista de staffers: ");

        for (Profile staffer : staffers) {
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

        Engine.getProfileController().send(Constant.SERVER_PREFIX + "§f" + Util.color(message));
    }

    @Command(name = "staffchat", aliases = {"sc"}, onlyStaffer = true)
    public void staffChat(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        Toggle toggle = profile.getToggle();

        toggle.setStaffChatEnabled(!toggle.isStaffChatEnabled());

        if (toggle.isStaffChatEnabled() && !toggle.isStaffChatMessagesEnabled())
            toggle.setStaffChatMessagesEnabled(true);

        profile.updateToggle(toggle);

        profile.send(toggle.isStaffChatEnabled()
                ? "§aVocê entrou no canal da staff."
                : "§cVocê saiu do canal da staff.");
    }
}
