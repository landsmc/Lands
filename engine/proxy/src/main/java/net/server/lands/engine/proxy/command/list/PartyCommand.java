package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.api.party.objects.invite.PartyInvite;
import net.server.lands.engine.api.party.objects.type.PartyType;
import net.server.lands.engine.api.party.objects.user.PartyUser;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.cache.extra.ConfirmationCache;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PartyCommand implements CommandInheritor {

    private final transient String
            PARTY_CHIEF_ONLY = "§cApenas o líder da party pode fazer isso.",
            IN_PARTY = "§cVocê já está em uma party.",
            NOT_IN_PARTY = "§cVocê não está em uma party.";

    @Completer(name = "party")
    public List<String> partyCompleter(ProxyCommandContext context) {
        List<String> list = new ArrayList<>(),
                subCommands = context.getSubCommands(),
                playerList = context.getPlayersNames();

        String[] args = context.getArgs();

        if (args.length > 0 && !args[0].isEmpty()) {
            String search = args[0].toLowerCase();

            for (String subCommand : subCommands) {
                if (subCommand.toLowerCase().startsWith(search))
                    list.add(subCommand);
            }

            for (String playerName : playerList) {
                if (playerName.toLowerCase().startsWith(search))
                    list.add(playerName);
            }
        } else {
            list.addAll(subCommands);
            list.addAll(playerList);
        }

        return list;
    }

    @Command(name = "party")
    public void party(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        List<String> commands = context.getSubCommands();

        if (args.length == 0) {
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " criar <tipo> <slots>",
                    "§c* " + label + " acabar",
                    "§c* " + label + " <jogador>",
                    "§c* " + label + " sair",
                    "§c* " + label + " chat (Alternativa: /pc)",
                    "§c* " + label + " aceitar <jogador>",
                    "§c* " + label + " remover <jogador>",
                    "§c* " + label + " membros",
                    "§c* " + label + " entrar <jogador>",
                    "§c* " + label + " transferir <jogador>",
                    "§c* " + label + " tipo <nome>");
            return;
        }

        if (!commands.contains(args[0].toLowerCase())) {
            Profile target = context.getProfile(args[0]);

            if (target == null || !Engine.getExecutor().isOnlinePlayer(target.getId()) || target.inServer(ServerType.AUTH)) {
                profile.send(TARGET_NOT_FOUND);
                return;
            }

            if (profile.equals(target)) {
                profile.send("§cVocê não pode convidar a si mesmo para uma party.");
                return;
            }

            if (target.hasParty()) {
                profile.send("§c" + target.getNickname() + " já está em uma party!");
                return;
            }

            if (!target.getToggle().isPartyInviteEnabled()) {
                profile.send("§c" + target.getNickname() + " não está aceitando convites de party.");
                return;
            }

            if (profile.hasParty() && PartyInvite.has(profile.getPartyId(), target.getId())) {
                profile.send("§c" + target.getNickname() + " já foi convidado para a sua party.");
                return;
            }

            Party party = profile.hasParty() ? profile.getParty() : new Party(profile);

            if (!party.isChief(profile.getId())) {
                profile.send(PARTY_CHIEF_ONLY);
                return;
            }

            if (party.isFull()) {
                profile.send("§cA sua party está cheia.");
                return;
            }

            if (!profile.hasParty())
                profile.setParty(party.getId());

            profile.send("§aVocê convidou '" + target.getNickname() + "' para a sua party.");

            // Mensagem de convite
            TextComponent inviteMessage = new TextComponent("\n");

            inviteMessage.addExtra(profile.getColoredName() + "§e convidou você para a party\n");

            TextComponent acceptButton = new TextComponent("§a§lCLIQUE AQUI");
            acceptButton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/party aceitar " + profile.getName()));

            inviteMessage.addExtra(acceptButton);
            inviteMessage.addExtra("§e para entrar.\n");

            target.send(inviteMessage);

            new PartyInvite(party.getId(), profile.getId(), target.getId());
        }
    }

    @Command(name = "party.criar", aliases = {"party.abrir"})
    public void partyOpen(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (profile.hasParty()) {
            profile.send(IN_PARTY);
            return;
        }

        String[] args = context.getArgs();

        // Tipo da party
        PartyType type = PartyType.PUBLIC;

        if (args.length == 1)
            type = PartyType.fromName(args[0]);

        // Definindo slots
        int totalSlots = 12;

        if (args.length == 2 && Util.isNumber(args[1])) {

            if (!profile.hasPermission(Constant.PARTY_SLOTS_PERMISSION) && !profile.isVip()) {
                profile.send("§cVocê não pode alterar o número de slots da sua party!",
                        "§cAdquira o rank " + GroupType.PRO.getColoredName() + "§c ou superior em: §e" + Constant.SERVER_STORE);
                return;
            }

            totalSlots = Integer.parseInt(args[1]);

            if (totalSlots <= 1)
                totalSlots = 12;
        }

        new Party(profile, type, totalSlots);
    }

    @Command(name = "party.acabar", aliases = {"party.deletar"})
    public void partyFinish(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasParty()) {
            profile.send(NOT_IN_PARTY);
            return;
        }

        Party party = profile.getParty();

        if (!party.isChief(profile.getId())) {
            profile.send(PARTY_CHIEF_ONLY);
            return;
        }

        UUID id = profile.getId();
        String code = "party_finish";

        if (!ConfirmationCache.has(code, id)) {

            profile.send("",
                    "§cDigite /" + context.getSubCommand() + " novamente para acabar a sua party.",
                    "");

            ConfirmationCache.save(code, id);
        } else {
            ConfirmationCache.remove(code, id);

            party.disband();
        }
    }

    @Command(name = "party.sair")
    public void partyQuit(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasParty()) {
            profile.send(NOT_IN_PARTY);
            return;
        }

        Party party = profile.getParty();

        if (party.isChief(profile.getId())) {
            profile.send("§cVocê não pode sair da sua party.");
            return;
        }

        System.out.println("chamando remove party para " + profile.getNickname());

        party.removeUser(profile.getId());

        System.out.println("Party remove chamado para " + profile.getNickname());
    }

    @Command(name = "party.chat", aliases = {"pc"})
    public void partyChat(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasParty()) {
            profile.send(NOT_IN_PARTY);
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <mensagem>.");
            return;
        }

        Party party = profile.getParty();

        String message = context.getMessage(0, args);

        party.send((party.isChief(profile.getId()) ? "§4(Líder) " : "") + profile.getColoredName() + ": §e" + message);
    }

    @Command(name = "party.aceitar")
    public void partyAccept(ProxyCommandContext context) {
        Profile receiver = context.getProfile();

        if (receiver.hasParty()) {
            receiver.send(IN_PARTY);
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            receiver.send("§cUso: /" + context.getSubCommand() + " <jogador>.");
            return;
        }

        Profile sender = context.getProfile(args[0]);

        if (sender == null || !Engine.getExecutor().isOnlinePlayer(sender.getId())) {
            receiver.send(TARGET_NOT_FOUND);
            return;
        }

        if (sender.equals(receiver)) {
            receiver.send(SAME_SENDER);
            return;
        }

        if (!sender.hasParty()) {
            receiver.send("§c" + sender.getNickname() + " não está em uma party.");
            return;
        }

        Party party = sender.getParty();

        if (!PartyInvite.has(party.getId(), receiver.getId())) {
            receiver.send("§cNenhum convite foi encontrado para a party de " + sender.getNickname() + ".");
            return;
        }

        PartyInvite.remove(party.getId(), receiver.getId());

        if (party.isFull()) {
            receiver.send("§cA party de " + sender.getNickname() + " está cheia.");
            return;
        }

        party.addUser(receiver.getId());

        receiver.send("§aVocê aceitou o convite de party de " + sender.getNickname() + ".");
    }

    @Command(name = "party.remover", aliases = {"party.expulsar"})
    public void partyRemove(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasParty()) {
            profile.send(NOT_IN_PARTY);
            return;
        }

        Party party = profile.getParty();

        if (!party.isChief(profile.getId())) {
            profile.send(PARTY_CHIEF_ONLY);
            return;
        }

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
            profile.send("§cVocê não pode remover a si mesmo da party.");
            return;
        }

        if (!party.isUser(target.getId())) {
            profile.send("§c" + target.getNickname() + " não está na sua party.");
            return;
        }

        profile.send("§cVocê removeu o jogador " + target.getNickname() + " da sua party.");

        party.removeUser(target.getId());
    }

    @Command(name = "party.membros", aliases = {"party.list"})
    public void partyMembers(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send(profile.hasParty()
                    ? getPartyMembersList(profile.getParty())
                    : "§cUso: /" + context.getSubCommand() + " <jogador>.");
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

        if (!target.hasParty()) {
            profile.send("§cO jogador " + target.getNickname() + " não está em uma party.");
            return;
        }

        profile.send(getPartyMembersList(target.getParty()));
    }

    protected String getPartyMembersList(Party party) {
        List<PartyUser> users = party.getUsers();

        StringBuilder builder = new StringBuilder("§aMembros (§f" + users.size() + "§a): ");

        int index = 1;
        boolean end = false;
        for (PartyUser user : users) {
            if (index >= users.size())
                end = true;

            String name = user.getProfile() != null ? user.getProfile().getNickname() : "§cErro";

            builder.append("§f")
                    .append(name)
                    .append("§f")
                    .append(end ? "." : ", ");

            index++;
        }

        return builder.toString();
    }

    @Command(name = "party.entrar")
    public void partyJoin(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (profile.hasParty()) {
            profile.send(IN_PARTY);
            return;
        }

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

        if (!target.hasParty()) {
            profile.send("§cO jogador " + target.getNickname() + " não está em uma party.");
            return;
        }

        Party party = target.getParty();

        if (!party.isType(PartyType.PUBLIC)) {
            profile.send("§cA party de " + target.getNickname() + " não é pública.");
            return;
        }

        if (party.isFull()) {
            profile.send("§cA party de " + target.getNickname() + " está cheia.");
            return;
        }

        party.addUser(profile.getId());

        profile.send("§aVocê entrou na party de " + target.getNickname() + ".");
    }

    @Command(name = "party.transferir")
    public void partyTransfer(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasParty()) {
            profile.send(NOT_IN_PARTY);
            return;
        }

        Party party = profile.getParty();

        if (!party.isChief(profile.getId())) {
            profile.send(PARTY_CHIEF_ONLY);
            return;
        }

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

        if (!target.hasParty()) {
            profile.send("§c" + target.getNickname() + " não está em uma party.");
            return;
        }

        if (!party.isUser(target.getId())) {
            profile.send("§c" + target.getNickname() + " não está na sua party.");
            return;
        }

        UUID id = profile.getId();
        String code = "party_transfer";

        if (!ConfirmationCache.has(code, id)) {

            profile.send("",
                    "§cDigite /" + context.getSubCommand() + " " + target.getNickname() + " novamente para transferir a party.",
                    "");

            ConfirmationCache.save(code, id);
        } else {
            party.setChief(target);

            profile.send("§eVocê transferiu a sua party para §b" + target.getNickname() + "§e.");

            ConfirmationCache.remove(code, id);
        }
    }

    @Command(name = "party.tipo")
    public void partyType(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasParty()) {
            profile.send(NOT_IN_PARTY);
            return;
        }

        Party party = profile.getParty();

        if (!party.isChief(profile.getId())) {
            profile.send(PARTY_CHIEF_ONLY);
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " <nome>.");
            return;
        }

        PartyType type = PartyType.fromName(args[0]);

        if (type == null) {
            profile.send("§cO tipo '" + args[0] + "' não foi encontrado.");
            return;
        }

        if (party.isType(type)) {
            profile.send("§cA sua party já está usando o tipo '" + type.getName() + "'.");
            return;
        }

        party.setType(type);
    }
}
