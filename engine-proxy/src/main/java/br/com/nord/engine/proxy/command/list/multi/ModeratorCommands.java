package br.com.nord.engine.proxy.command.list.multi;

import br.com.nord.engine.Constant;
import br.com.nord.engine.Engine;
import br.com.nord.engine.command.CommandInheritor;
import br.com.nord.engine.command.CommandSender;
import br.com.nord.engine.command.annotation.Command;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.profile.metadata.group.type.GroupType;
import br.com.nord.engine.profile.metadata.toggle.Toggle;
import br.com.nord.engine.proxy.command.structure.ProxyCommandContext;
import br.com.nord.engine.util.Util;

public class ModeratorCommands implements CommandInheritor {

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
