package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.backend.database.type.redis.message.list.account.tag.AccountTagChangeMessage;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.api.clan.metadata.invite.ClanInvite;
import br.lands.dev.engine.api.clan.metadata.user.ClanUser;
import br.lands.dev.engine.api.clan.metadata.user.role.ClanRole;
import br.lands.dev.engine.backend.data.list.api.ClanData;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.clan.AccountClanInfoMessage;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.util.list.cache.CacheProvider;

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
            VALIDATE_TAG = Pattern.compile("^[A-Z0-9]{3,6}$");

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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        List<String> subCommands = context.getSubCommands();

        if (args.length == 0 || subCommands.stream().noneMatch(subCommand -> subCommand.equalsIgnoreCase(args[0])))
            account.send("§cUso do " + label + ":",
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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (!account.isVip() && !account.hasPermission(Constant.CLAN_ACCESS_PERMISSION)) {
            account.send("§cVocê não pode criar clãs! Adquira o rank " + GroupType.LANDS.getColoredName()
                         + "§c ou compre o acesso em: §e" + Constant.SERVER_STORE);
            return;
        }

        if (account.hasClan()) {
            account.send(ALREADY_CLAN_MESSAGE);
            return;
        }

        if (args.length <= 1) {
            account.send("§cUso: /" + context.getSubCommand() + " (nome) (tag).");
            return;
        }

        String name = args[0];

        if (!VALIDATE_NAME.matcher(name).matches()) {
            account.send("§cO nome do seu clã é inválido!",
                    "§cSomente letras, números com 2 a 16 caracteres.");
            return;
        }

        if (data.hasWithName(name)) {
            account.send("§cUm clã com o nome '" + name + "' já existe.");
            return;
        }

        String tag = args[1];

        if (!VALIDATE_TAG.matcher(tag).matches()) {
            account.send("§cA tag do seu clã é inválida!",
                    "§cSomente letras maiúsculas, números e de 3-6 caractéres.");
            return;
        }

        if (data.hasWithTag(tag)) {
            account.send("§cUm clã com a tag '" + tag.toUpperCase() + "' já existe.");
            return;
        }

        UUID id = UUID.randomUUID();

        Clan clan = new Clan(account.getId(), id, name, tag);

        account.setClan(clan.getId());

        account.send("§aVocê criou o seu clã '" + name + "/" + tag + "' com sucesso.");
    }

    @Command(name = "clan.apagar")
    public void clanDelete(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (!clan.isAuthor(account.getId())) {
            account.send("§cVocê não pode apagar o seu clã.");
            return;
        }

        if (!Boolean.TRUE.equals(deleteCache.getCache().getIfPresent(account.getId()))) {
            account.send("",
                    "§cDigite /" + context.getSubCommand() + " novamente para apagar o seu clã.",
                    "");

            deleteCache.getCache().put(account.getId(), true);
            return;
        }

        clan.disband();

        account.send("§cO seu clã foi apagado com sucesso.");

        deleteCache.getCache().invalidate(account.getId());
    }

    @Command(name = "clan.convidar")
    public void clanInvite(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (!clan.hasRole(account.getId(), ClanRole.INTEGRATOR)) {
            account.send("§cVocê não pode convidar outros jogadores! É necessário ter a função " + ClanRole.INTEGRATOR.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null || !target.isOnline()) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (target.hasClan()) {
            account.send("§cO jogador " + target.getNickname() + " já está em um clã.");
            return;
        }

        if (!target.getToggle().isClanInviteEnabled()) {
            account.send("§cO jogador " + target.getNickname() + " não está recebendo convites de clã.");
            return;
        }

        if (data.hasInvite(target.getId(), account.getId())) {
            account.send("§cVocê já enviou um convite de clã para " + target.getNickname() + ".");
            return;
        }

        ClanInvite invite = new ClanInvite(account.getId(), target.getId(), clan.getId());

        data.addInvite(invite);

        account.send("§aVocê convidou " + target.getNickname() + " para o seu clã.");

        TextComponent message = new TextComponent("\n");

        message.addExtra("§eVocê foi convidado para entrar no clã §b" + clan.getName() + "§e por §b" + account.getName() + "§e!\n");

        TextComponent accept = new TextComponent("§a§lACEITAR");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/clan entrar " + account.getName()));

        message.addExtra("§eVocê deseja ");
        message.addExtra(accept);
        message.addExtra("§e o convite?");

        target.send(message);
    }

    @Command(name = "clan.expulsar")
    public void clanKick(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (!clan.hasRole(account.getId(), ClanRole.INTEGRATOR)) {
            account.send("§cVocê não pode expulsar outros jogadores! É necessário ser " + ClanRole.INTEGRATOR.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        ClanUser user = clan.getUser(target.getId());

        if (!clan.isUser(target.getId())) {
            account.send("§cO jogador não faz parte do seu clã.");
            return;
        }

        if (!clan.hasRole(account.getId(), user.getRole()) && !clan.isAuthor(account.getId())) {
            account.send("§cVocê não pode expulsar membros superiores ou iguais à você.");
            return;
        }

        clan.removeUser(target);

        account.send("§cVocê expulsou o jogador " + target.getName() + " do seu clã.");
    }

    @Command(name = "clan.promover")
    public void clanPromote(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (!clan.hasRole(account.getId(), ClanRole.ADMIN)) {
            account.send("§cVocê não pode promover outros membros do clã. É necessário ser " + ClanRole.ADMIN.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        ClanUser user = clan.getUser(target.getId());

        if (user == null) {
            account.send("§cO jogador " + target.getNickname() + " não faz parte do seu clã.");
            return;
        }

        if (clan.hasRole(user.getId(), ClanRole.ADMIN)) {
            account.send("§cO jogador " + target.getNickname() + " já está exercendo uma função superior.");
            return;
        }

        ClanRole next = ClanRole.values()[user.getRole().ordinal() + 1];

        clan.setRole(account, target, next);

        account.send("§aVocê promoveu o jogador " + target.getNickname() + " para " + next.getColoredName() + "§a.");
    }

    @Command(name = "clan.rebaixar")
    public void clanDemote(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (!clan.hasRole(account.getId(), ClanRole.ADMIN)) {
            account.send("§cVocê não pode rebaixar outros membros do clã. É necessário ser " + ClanRole.ADMIN.getColoredName() + "§c ou superior.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getSubCommand() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        ClanUser user = clan.getUser(target.getId());

        if (user == null) {
            account.send("§cO jogador " + target.getNickname() + " não faz parte do seu clã.");
            return;
        }

        if (clan.hasRole(user.getId(), ClanRole.DEFAULT)) {
            account.send("§cO jogador " + target.getNickname() + " já está exercendo uma função inferior.");
            return;
        }

        ClanRole previous = ClanRole.values()[user.getRole().ordinal() - 1];

        clan.setRole(account, target, previous);

        account.send("§aVocê rebaixou o jogador " + target.getNickname() + " para " + previous.getColoredName() + "§a.");
    }

    @Command(name = "clan.sair")
    public void clanLeave(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (clan.isAuthor(account.getId())) {
            account.send("§cVocê não pode sair do seu clã. Utilize /clan apagar.");
            return;
        }

        clan.removeUser(account);

        account.send("§cVocê saiu do seu clã atual.");
    }

    @Command(name = "clan.entrar")
    public void clanJoin(ProxyCommandContext context) {
        Account receiver = context.getAccount();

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
            Account sender = context.getAccount(args[0]);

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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getSubCommand() + " (nome/tag).");
            return;
        }

        Clan clan = data.fromName(args[0], false);

        if (clan == null) {
            clan = data.fromTag(args[0], false);

            if (clan == null) {
                account.send("§cO clã solicitado não foi encontrado.");
                return;
            }
        }

        new AccountClanInfoMessage(account, clan, AccountClanInfoMessage.InfoType.GENERAL).submit();
    }

    @Command(name = "clan.membros")
    public void clanMembers(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        new AccountClanInfoMessage(account, clan, AccountClanInfoMessage.InfoType.MEMBERS).submit();
    }

    @Command(name = "clan.tag")
    public void clanTag(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        if (!clan.isAuthor(account.getId())) {
            account.send("§cVocê não pode alterar a clã tag.");
            return;
        }

        new AccountClanInfoMessage(account, clan, AccountClanInfoMessage.InfoType.TAG).submit();
    }

    @Command(name = "clan.chat")
    public void clanChat(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send(NOT_ALREADY_CLAN_MESSAGE);
            return;
        }

        Clan clan = account.getClan();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getSubCommand() + " (mensagem).");
            return;
        }

        ClanUser user = clan.getUser(account.getId());

        String message = context.getMessage(0, args);

        clan.send(user.getColoredName() + ": §f" + message);
    }
}
