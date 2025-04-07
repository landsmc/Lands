package net.server.lands.engine.proxy.command.list.multi;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.toggle.Toggle;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;

import java.util.ArrayList;
import java.util.List;

public class MessageCommands implements CommandInheritor {

    private final String MESSAGE_FORMAT = "§8[%s §f" + Constant.ARROW_SYMBOL + " %s§8] §e%s";

    @Completer(name = "tell", subCommands = {"msg", "message"})
    public List<String> tellCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Command(name = "tell", aliases = {"msg", "message"})
    public void tell(ProxyCommandContext context) {
        Profile sender = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 1 && args[0].equalsIgnoreCase("stats")) {
            Toggle toggle = sender.getToggle();

            toggle.setDirectEnabled(!toggle.isDirectEnabled());
            sender.updateToggle(toggle);

            sender.send(toggle.isDirectEnabled()
                    ? "§aAs suas mensagens diretas foram ativadas."
                    : "§cAs suas mensagens diretas foram desativadas.");

            return;
        }

        if (args.length <= 1) {
            sender.send("§cUso: /" + context.getLabel() + " (jogador) (mensagem).");
            return;
        }

        if (!sender.getToggle().isDirectEnabled()) {
            sender.send("§cAs suas mensagens diretas estão desativadas. Use /" + context.getLabel() + " stats para ativar.");
            return;
        }

        Profile receiver = context.getProfile(args[0]);

        if (receiver == null || !Engine.getService().isOnlinePlayer(receiver.getId())) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (sender.equals(receiver)) {
            sender.send("§cVocê não pode enviar mensagens para si mesmo.");
            return;
        }

        if (!receiver.getToggle().isDirectEnabled()) {
            sender.send("§cO jogador " + receiver.getNickname() + " não está recebendo mensagens diretas.");
            return;
        }

        if (sender.hasBlock(receiver.getId()) || receiver.hasBlock(sender.getId())) {
            sender.send("§cVocê não pode enviar mensagens para jogadores bloqueados.");
            return;
        }

        String message = context.getMessage(1, args);

        sender.setLastMessage(receiver.getId());
        receiver.setLastMessage(sender.getId());

        sender.send(String.format(MESSAGE_FORMAT, sender.getColoredName(), receiver.getColoredName(), message));
        receiver.send(String.format(MESSAGE_FORMAT, sender.getColoredName(), receiver.getColoredName(), message));
    }

    @Command(name = "reply", aliases = {"r", "responder"})
    public void reply(ProxyCommandContext context) {
        Profile sender = context.getProfile();

        if (!sender.hasLastMessage()) {
            sender.send("§cVocê não tem mensagens para responder!");
            return;
        }

        if (!sender.getToggle().isDirectEnabled()) {
            sender.setLastMessage(Constant.CONSOLE_ID);
            sender.send("§cAs suas mensagens diretas estão desativadas. Use /" + context.getLabel() + " stats para ativar.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getLabel() + " (mensagem).");
            return;
        }

        Profile receiver = sender.getLastMessage();

        if (receiver == null || !Engine.getService().isOnlinePlayer(receiver.getId())) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (!receiver.getToggle().isDirectEnabled()) {
            sender.setLastMessage(Constant.CONSOLE_ID);
            sender.send("§cO jogador " + receiver.getNickname() + " não está recebendo mensagens diretas.");
            return;
        }

        if (sender.hasBlock(receiver.getId()) || receiver.hasBlock(sender.getId())) {
            sender.send("§cVocê não pode enviar mensagens para jogadores bloqueados.");
            return;
        }

        String message = context.getMessage(0, args);

        sender.setLastMessage(receiver.getId());
        receiver.setLastMessage(sender.getId());

        sender.send(String.format(MESSAGE_FORMAT, sender.getColoredName(), receiver.getColoredName(), message));
        receiver.send(String.format(MESSAGE_FORMAT, sender.getColoredName(), receiver.getColoredName(), message));
    }
}
