package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.friend.ProfileFriendSeeMessage;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.list.cache.extra.ConfirmationCache;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FriendCommand implements CommandInheritor {

    @Completer(name = "amigo")
    public List<String> friendCompleter(ProxyCommandContext context) {
        List<String> list = new ArrayList<>(),
                subCommands = context.getSubCommands();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String search = args[0].toLowerCase();

            for (String subCommand : subCommands) {
                if (subCommand.toLowerCase().startsWith(search))
                    list.add(subCommand);
            }

        } else {
            list.addAll(subCommands);
        }

        return list;
    }

    @Command(name = "amigo", aliases = {"friend"})
    public void friend(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        List<String> subCommands = context.getSubCommands();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0 || subCommands.stream().noneMatch(command -> command.equalsIgnoreCase(args[0])))
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " ver",
                    "§c* " + label + " adicionar <jogador>",
                    "§c* " + label + " remover <jogador>",
                    "§c* " + label + " aceitar <jogador>",
                    "§c* " + label + " recusar <jogador>",
                    "§c* " + label + " cancelar <jogador>");
    }

    @Command(name = "amigo.ver", aliases = {"friend.ver"})
    public void friendSee(ProxyCommandContext context) {
        new ProfileFriendSeeMessage(context.getPlayer().getUniqueId()).submit();
    }

    @Command(name = "amigo.adicionar", aliases = {"friend.adicionar"})
    public void friendAdd(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <jogador>.");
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

        if (profile.isFriend(target.getId()) || target.isFriend(profile.getId())) {
            profile.send("§cVocê e " + target.getNickname() + " já são amigos.");
            return;
        }

        if (!target.getToggle().isFriendRequestEnabled()) {
            profile.send("§c" + target.getNickname() + " não está aceitando pedidos de amizade.");
            return;
        }

        if (target.hasFriendRequest(profile.getId())) {
            profile.send("§cVocê já enviou um pedido de amizade para " + target.getNickname() + ".");
            return;
        }

        profile.addFriendSubmit(target.getId());
        target.addFriendRequest(profile.getId());

        TextComponent message = new TextComponent("\n§e" + profile.getColoredName() + "§e enviou um pedido de amizade.");

        TextComponent accept = new TextComponent("§a§lAQUI");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + context.getLabel() + " aceitar " + profile.getName()));

        TextComponent refuse = new TextComponent("§c§lAQUI");
        refuse.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + context.getLabel() + " recusar " + profile.getName()));

        message.addExtra("\n");
        message.addExtra("§eClique ");
        message.addExtra(accept);
        message.addExtra("§e para aceitar, ou ");
        message.addExtra(refuse);
        message.addExtra("§e para recusar.");
        message.addExtra("\n");

        target.send(message);

        profile.send("§aVocê enviou um pedido de amizade para '" + target.getNickname() + "'.");
    }

    @Command(name = "amigo.remover", aliases = {"friend.remover"})
    public void friendRemove(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <jogador>.");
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

        if (!profile.isFriend(target.getId()) || !target.isFriend(profile.getId())) {
            profile.send("§cVocê e " + target.getNickname() + " não são amigos.");
            return;
        }

        UUID id = profile.getId();
        String code = "friend_remove";

        if (!ConfirmationCache.has(code, id)) {

            profile.send("",
                    "§cDigite /" + context.getSubCommand() + " " + target.getName() + " novamente para desfazer a amizade.",
                    "");

            ConfirmationCache.save(code, id);
        } else {
            ConfirmationCache.remove(code, id);

            profile.removeFriend(target.getId());
            target.removeFriend(profile.getId());

            profile.send("§cVocê desfez a sua amizade com " + target.getName() + ".");
            target.send("§c" + profile.getName() + " desfez a amizade entre vocês.");
        }
    }

    @Command(name = "amigo.aceitar", aliases = {"friend.aceitar"})
    public void friendAccept(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <jogador>.");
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

        if (!profile.hasFriendRequest(target.getId())) {
            profile.send("§cO jogador " + target.getNickname() + " não enviou um pedido de amizade.");
            return;
        }

        profile.removeFriendRequest(target.getId());
        target.removeFriendSubmit(profile.getId());

        profile.addFriend(target.getId());
        target.addFriend(profile.getId());

        profile.send("§aVocê aceitou o pedido de amizade do '" + target.getNickname() + "'.");
        target.send("§a" + profile.getNickname() + " aceitou o seu pedido de amizade.");
    }

    @Command(name = "amigo.recusar", aliases = {"friend.recusar"})
    public void friendRefuse(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <jogador>.");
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

        if (!profile.hasFriendRequest(target.getId())) {
            profile.send("§cO jogador " + target.getNickname() + " não enviou um pedido de amizade.");
            return;
        }

        profile.removeFriendRequest(target.getId());
        target.removeFriendSubmit(profile.getId());

        profile.send("§cVocê recusou o pedido de amizade do '" + target.getNickname() + "'.");
        target.send("§c" + profile.getNickname() + " recusou o seu pedido de amizade.");
    }

    @Command(name = "amigo.cancelar", aliases = {"friend.cancelar"})
    public void friendCancel(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <jogador>.");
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

        if (!profile.hasFriendSubmit(target.getId())) {
            profile.send("§cVocê não enviou um pedido de amizade para " + target.getNickname() + ".");
            return;
        }

        profile.removeFriendSubmit(target.getId());
        target.removeFriendRequest(profile.getId());

        profile.send("§cVocê cancelou o pedido de amizade para '" + target.getNickname() + "'.");
        target.send("§c" + profile.getNickname() + " cancelou o pedido de amizade.");
    }
}
