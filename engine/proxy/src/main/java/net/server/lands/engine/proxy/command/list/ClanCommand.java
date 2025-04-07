package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.invite.ClanInvite;
import net.server.lands.engine.api.clan.metadata.user.ClanUser;
import net.server.lands.engine.api.clan.metadata.user.role.ClanRole;
import net.server.lands.engine.backend.data.list.api.ClanData;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.list.cache.CacheProvider;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class ClanCommand implements CommandInheritor {

    private final ClanData data = Engine.getClanData();

    // Caches
    private final CacheProvider<UUID, Boolean> deleteCache = new CacheProvider<>(id -> false, Duration.ofSeconds(3), 100);

    // Validators
    private final Pattern VALIDATE_NAME = Pattern.compile("^[a-zA-Z0-9]{2,16}$"),
            VALIDATE_TAG = Pattern.compile("^[A-Z0-9]{4,5}$");

    // Messages
    private final String ALREADY_CLAN_MESSAGE = "§cVocê já está em um clan.",
            NOT_ALREADY_CLAN_MESSAGE = "§cVocê não possui um clan.";

    @Completer(name = "clan")
    public List<String> clanCompleter(ProxyCommandContext context) {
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

    @Command(name = "clan")
    public void clan(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        List<String> subCommands = context.getSubCommands();

        if (args.length == 0 || subCommands.stream().noneMatch(subCommand -> subCommand.equalsIgnoreCase(args[0])))
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " criar (nome) (tag) - §eCrie um clã para você.",
                    "§c* " + label + " apagar - §eApague o seu clã.",
                    "§c* " + label + " convidar (jogador) - §eConvide um jogador para o clã.",
                    "§c* " + label + " expulsar (jogador) - §eExpulse um membro do clã.",
                    "§c* " + label + " promover (jogador) - §ePromova um membro de função.",
                    "§c* " + label + " rebaixar (jogador) - §eRebaixe um membro de função.",
                    "§c* " + label + " sair - §eSaia do seu clã.",
                    "§c* " + label + " entrar (nome/tag/jogador) - §eAceite um convite de clã.",
                    "§c* " + label + " ver (nome/tag) - §eVeja as informações de um clã.",
                    "§c* " + label + " membros - §eVeja os membros do seu clã.",
                    "§c* " + label + " tag - §eCustomize a tag do seu clã.",
                    "§c* " + label + " chat (mensagem) - §eEnvie uma mensagem para os membros.");
    }

    @Command(name = "clan.criar")
    public void clanCreate(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (!profile.isVip() && !profile.hasPermission(Constant.CLAN_ACCESS_PERMISSION)) {
            profile.send("§cVocê não pode criar clãs! Adquira o rank " + GroupType.LANDS.getColoredName()
                    + "§c ou compre o acesso em: §e" + Constant.SERVER_STORE);
            return;
        }

        if (profile.hasClan()) {
            profile.send(ALREADY_CLAN_MESSAGE);
            return;
        }

        if (args.length <= 1) {
            profile.send("§cUso: /" + context.getSubCommand() + " (nome) (tag).");
            return;
        }

        String name = args[0];

        if (!VALIDATE_NAME.matcher(name).matches()) {
            profile.send("§cO nome do seu clã é inválido!",
                    "§cSomente letras, números com 2 a 16 caracteres.");
            return;
        }

        if (data.hasWithName(name)) {
            profile.send("§cUm clã com o nome '" + name + "' já existe.");
            return;
        }

        String tag = args[1];

        if (!VALIDATE_TAG.matcher(tag).matches()) {
            profile.send("§cA tag do seu clã é inválida!",
                    "§cSomente letras maiúsculas, números com 4 a 5 caracteres.");
            return;
        }

        if (data.hasWithTag(tag)) {
            profile.send("§cUm clã com a tag '" + tag.toUpperCase() + "' já existe.");
            return;
        }

        UUID id = UUID.randomUUID();

        Clan clan = new Clan(profile.getId(), id, name, tag);

        profile.setClan(clan.getId());

        profile.send("§aVocê criou o seu clã '" + name + "/" + tag + "' com sucesso.");
    }

    @Command(name = "clan.apagar")
    public void clanDelete(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (!clan.isAuthor(profile.getId())) {
            profile.send("§cVocê não pode apagar o seu clã.");
            return;
        }

        if (!Boolean.TRUE.equals(deleteCache.getCache().getIfPresent(profile.getId()))) {
            profile.send("",
                    "§cDigite /" + context.getSubCommand() + " novamente para apagar o seu clã.",
                    "");

            deleteCache.getCache().put(profile.getId(), true);
            return;
        }

        clan.disband();

        profile.send("§cO seu clã foi apagado com sucesso.");

        deleteCache.getCache().invalidate(profile.getId());
    }

    @Command(name = "clan.convidar")
    public void clanInvite(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (!clan.hasRole(profile.getId(), ClanRole.INTEGRATOR)) {
            profile.send("§cVocê não pode convidar outros jogadores! É necessário ter a função " + ClanRole.INTEGRATOR.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null || !target.isOnline()) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        if (target.hasClan()) {
            profile.send("§cO jogador " + target.getNickname() + " já está em um clã.");
            return;
        }

        if (!target.getToggle().isClanInviteEnabled()) {
            profile.send("§cO jogador " + target.getNickname() + " não está recebendo convites de clã.");
            return;
        }

        if (data.hasInvite(target.getId(), profile.getId())) {
            profile.send("§cVocê já enviou um convite de clã para " + target.getNickname() + ".");
            return;
        }

        ClanInvite invite = new ClanInvite(profile.getId(), target.getId(), clan.getId());

        data.addInvite(invite);

        profile.send("§aVocê convidou " + target.getNickname() + " para o seu clã.");

        TextComponent message = new TextComponent("\n");

        message.addExtra("§eVocê foi convidado para entrar no clã §b" + clan.getName() + "§e por §b" + profile.getName() + "§e!\n");

        TextComponent accept = new TextComponent("§a§lACEITAR");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/clan entrar " + profile.getName()));

        message.addExtra("§eVocê deseja ");
        message.addExtra(accept);
        message.addExtra("§e o convite?");

        target.send(message);
    }

    @Command(name = "clan.expulsar")
    public void clanKick(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (!clan.hasRole(profile.getId(), ClanRole.INTEGRATOR)) {
            profile.send("§cVocê não pode expulsar outros jogadores! É necessário ser " + ClanRole.INTEGRATOR.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        ClanUser user = clan.getUser(target.getId());

        if (!clan.isUser(target.getId())) {
            profile.send("§cO jogador não faz parte do seu clã.");
            return;
        }

        if (!clan.hasRole(profile.getId(), user.getRole()) && !clan.isAuthor(profile.getId())) {
            profile.send("§cVocê não pode expulsar membros superiores ou iguais à você.");
            return;
        }

        clan.removeUser(target);

        profile.send("§cVocê expulsou o jogador " + target.getName() + " do seu clã.");
    }

    @Command(name = "clan.promover")
    public void clanPromote(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (!clan.hasRole(profile.getId(), ClanRole.ADMIN)) {
            profile.send("§cVocê não pode promover outros membros do clã. É necessário ser " + ClanRole.ADMIN.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        ClanUser user = clan.getUser(target.getId());

        if (user == null) {
            profile.send("§cO jogador " + target.getNickname() + " não faz parte do seu clã.");
            return;
        }

        if (clan.hasRole(user.getId(), ClanRole.ADMIN)) {
            profile.send("§cO jogador " + target.getNickname() + " já está exercendo uma função superior.");
            return;
        }

        ClanRole next = ClanRole.values()[user.getRole().ordinal() + 1];

        clan.setRole(profile, target, next);

        profile.send("§aVocê promoveu o jogador " + target.getNickname() + " para " + next.getColoredName() + "§a.");
    }

    @Command(name = "clan.rebaixar")
    public void clanDemote(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (!clan.hasRole(profile.getId(), ClanRole.ADMIN)) {
            profile.send("§cVocê não pode rebaixar outros membros do clã. É necessário ser " + ClanRole.ADMIN.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        ClanUser user = clan.getUser(target.getId());

        if (user == null) {
            profile.send("§cO jogador " + target.getNickname() + " não faz parte do seu clã.");
            return;
        }

        if (clan.hasRole(user.getId(), ClanRole.DEFAULT)) {
            profile.send("§cO jogador " + target.getNickname() + " já está exercendo uma função inferior.");
            return;
        }

        ClanRole previous = ClanRole.values()[user.getRole().ordinal() - 1];

        clan.setRole(profile, target, previous);

        profile.send("§aVocê rebaixou o jogador " + target.getNickname() + " para " + previous.getColoredName() + "§a.");
    }

    @Command(name = "clan.sair")
    public void clanLeave(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (clan.isAuthor(profile.getId())) {
            profile.send("§cVocê não pode sair do seu clã. Utilize /clan apagar.");
            return;
        }

        clan.removeUser(profile);

        profile.send("§cVocê saiu do seu clã atual.");
    }

    @Command(name = "clan.entrar")
    public void clanJoin(ProxyCommandContext context) {
        Profile receiver = context.getProfile();

        if (receiver.hasClan()) {
            receiver.send(ALREADY_CLAN_MESSAGE);
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            receiver.send("§cUso: /" + context.getSubCommand() + " (nome/tag/jogador).");
            return;
        }

        ClanInvite invite = data.getInvite(receiver.getId(), args[0]);

        if (invite == null) {
            Profile sender = context.getProfile(args[0]);

            if (sender != null)
                invite = data.getInvite(receiver.getId(), sender.getId());

            if (invite == null) {
                receiver.send("§cNão há convites de clã para você.");
                return;
            }
        }

        data.removeInvite(invite);

        Clan clan = invite.getClan();

        clan.addUser(receiver);

        receiver.send("§aVocê aceitou o convite para entrar no clã '" + clan.getName() + "'.");
    }

    @Command(name = "clan.ver")
    public void clanSee(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " (nome/tag).");
            return;
        }

        Clan clan = data.fromName(args[0], false);

        if (clan == null) {
            clan = data.fromTag(args[0], false);

            if (clan == null) {
                profile.send("§cO clã solicitado não foi encontrado.");
                return;
            }
        }

        new ProfileClanInfoMessage(profile, clan, ProfileClanInfoMessage.InfoType.GENERAL).submit();
    }

    @Command(name = "clan.membros")
    public void clanMembers(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        new ProfileClanInfoMessage(profile, clan, ProfileClanInfoMessage.InfoType.MEMBERS).submit();
    }

    @Command(name = "clan.tag")
    public void clanTag(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        if (!clan.isAuthor(profile.getId())) {
            profile.send("§cVocê não pode alterar a clã tag.");
            return;
        }

        new ProfileClanInfoMessage(profile, clan, ProfileClanInfoMessage.InfoType.TAG).submit();
    }

    @Command(name = "clan.chat")
    public void clanChat(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (!profile.hasClan()) {
            profile.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = profile.getClan();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getSubCommand() + " (mensagem).");
            return;
        }

        ClanUser user = clan.getUser(profile.getId());

        String message = context.getMessage(0, args);

        clan.send(user.getColoredName() + ": §f" + message);
    }
}
