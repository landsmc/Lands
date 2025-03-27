package net.server.lands.engine.proxy.command.list.multi;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.CommandSender;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.toggle.Toggle;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.proxy.service.config.ConfigHandler;
import net.server.lands.engine.util.Util;

public class ModeratorCommands implements CommandInheritor {

    @Command(name = "reloadconfig", aliases = {"rlc"}, group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void reloadConfig(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        if (ConfigHandler.reload())
            sender.send("§aA configuração foi reiniciada com sucesso.");
        else
            sender.send("§cNão foi possível reiniciar a configuração do servidor.");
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
