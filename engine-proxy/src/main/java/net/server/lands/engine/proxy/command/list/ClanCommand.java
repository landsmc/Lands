package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.invite.ClanInvite;
import net.server.lands.engine.api.clan.metadata.user.role.ClanRole;
import net.server.lands.engine.backend.data.list.api.ClanData;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.list.cache.CacheCreator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class ClanCommand implements CommandInheritor {

    private final ClanData data = Engine.getClanData();

    // Caches
    private final CacheCreator<UUID, Boolean> deleteCache = new CacheCreator<>(3, 100, id -> false);
    private final CacheCreator<UUID, List<ClanInvite>> inviteCache = new CacheCreator<>(120, 100, id -> new ArrayList<>());

    // Validators
    private final Pattern VALIDATE_NAME = Pattern.compile("^[a-zA-Z0-9]{2,16}$"),
            VALIDATE_TAG = Pattern.compile("^[A-Z0-9]{4,5}$");

    // Messages
    private final String ALREADY_CLAN_MESSAGE = "§cVocê já está em um clan.",
            NOT_ALREADY_CLAN_MESSAGE = "§cVocê não possui um clan.";

    @Command(name = "clan")
    public void clan(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        List<String> subCommands = context.getSubCommands();

        if (args.length == 0 || subCommands.stream().noneMatch(subCommand -> subCommand.equalsIgnoreCase(args[0])))
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " criar (nome) (tag)",
                    "§c* " + label + " apagar",
                    "§c* " + label + " convidar (jogador)",
                    "§c* " + label + " expulsar (jogador)",
                    "§c* " + label + " promover (jogador)",
                    "§c* " + label + " rebaixar (jogador)",
                    "§c* " + label + " sair",
                    "§c* " + label + " entrar (nome/tag)",
                    "§c* " + label + " ver (nome/tag)",
                    "§c* " + label + " membros",
                    "§c* " + label + " tag");
    }

    @Command(name = "clan.criar")
    public void clanCreate(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (!profile.isVip() || !profile.hasPermission(Constant.CLAN_ACCESS_PERMISSION)) {
            profile.send("§cVocê não pode criar clãs! Adquira o rank " + GroupType.ULTRA.getColoredName()
                    + "§c ou compre o acesso em: §e" + Constant.SERVER_STORE);
            return;
        }

        if (profile.hasClan()) {
            profile.send(ALREADY_CLAN_MESSAGE);
            return;
        }

        if (args.length <= 1) {
            profile.send("§cUso: /" + context.getLabel() + " criar (nome) (tag).");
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
                    "§cDigite /" + context.getCommandLabel() + " novamente para apagar o seu clã.",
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
            profile.send("§cUso: /" + context.getCommandLabel() + " (jogador).");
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

        List<ClanInvite> invites = inviteCache.getCache().getIfPresent(profile.getId());

        if (invites == null)
            invites = new ArrayList<>();

        if (invites.stream().anyMatch(invite -> invite.getReceiver().equals(target.getId()))) {
            profile.send("§cVocê já enviou um convite para " + target.getNickname() + ".");
            return;
        }

        ClanInvite invite = new ClanInvite(profile.getId(), target.getId(), clan.getId());

        invites.add(invite);
        inviteCache.getCache().put(profile.getId(), invites);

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
}
