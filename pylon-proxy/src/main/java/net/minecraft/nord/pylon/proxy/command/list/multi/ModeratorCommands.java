package net.minecraft.nord.pylon.proxy.command.list.multi;

import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.command.CommandInheritor;
import net.minecraft.nord.pylon.command.CommandSender;
import net.minecraft.nord.pylon.command.annotation.Command;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;
import net.minecraft.nord.pylon.profile.metadata.toggle.Toggle;
import net.minecraft.nord.pylon.proxy.command.structure.ProxyCommandContext;
import net.minecraft.nord.pylon.util.Util;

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
