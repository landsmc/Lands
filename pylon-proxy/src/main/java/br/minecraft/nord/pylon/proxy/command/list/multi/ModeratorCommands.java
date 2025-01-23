package br.minecraft.nord.pylon.proxy.command.list.multi;

import br.minecraft.nord.pylon.Constant;
import br.minecraft.nord.pylon.Pylon;
import br.minecraft.nord.pylon.command.CommandInheritor;
import br.minecraft.nord.pylon.command.CommandSender;
import br.minecraft.nord.pylon.command.annotation.Command;
import br.minecraft.nord.pylon.profile.Profile;
import br.minecraft.nord.pylon.profile.metadata.group.type.GroupType;
import br.minecraft.nord.pylon.profile.metadata.toggle.Toggle;
import br.minecraft.nord.pylon.proxy.command.structure.ProxyCommandContext;
import br.minecraft.nord.pylon.util.Util;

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

        Pylon.getProfileController().send(Constant.SERVER_PREFIX + "§f" + Util.color(message));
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
