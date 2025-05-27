package br.lands.dev.engine.proxy.command.list;

import net.md_5.bungee.api.ProxyServer;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import br.lands.dev.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import br.lands.dev.engine.api.clan.metadata.tag.enums.ClanTagCategory;
import br.lands.dev.engine.api.geography.builder.GeographyBuilder;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.api.medal.cache.MedalCacheLoader;
import br.lands.dev.engine.api.packet.PacketBuilder;
import br.lands.dev.engine.api.packet.cache.PacketCacheLoader;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.account.metadata.assignment.Assignment;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.permission.Permission;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.builder.enums.TagCategory;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.util.list.DateUtil;
import br.lands.dev.engine.util.list.TimeUtil;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ProfileCommand implements CommandInheritor {

    protected final List<String> subCommandList = Arrays.asList("group", "permission", "packet", "tag", "clantag", "medal");

    @Completer(name = "account", subCommands = {"acc", "profile", "perfil"})
    public List<String> profileCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Command(name = "account", aliases = {"acc", "profile", "perfil"}, onlyPlayer = false)
    public void profile(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        Account staff = context.getAccount();

        String label = context.getLabel();

        if (args.length == 0) {

            if (sender.isPlayer())
                sendProfileInformation(sender, staff);
            else
                sendSubCommandList(sender, label);

            return;
        }

        if (sender.isPlayer() && !staff.hasGroup(GroupType.MOD)) {
            sender.send("§cVocê não pode visualizar o perfíl de outros jogadores.");
            return;
        }

        Account account = context.getAccount(args[0], true);

        if (account == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (args.length == 1) {
            sendProfileInformation(sender, account);
            return;
        }

        String commandSearch = args[1].toLowerCase();

        if (subCommandList.stream().noneMatch(subCommand -> subCommand.equalsIgnoreCase(commandSearch))) {
            sendSubCommandList(sender, label);
            return;
        }

        switch (commandSearch) {
            case "group": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " group:",
                            "§c* /" + label + " (jogador) group add (tipo) [tempo]",
                            "§c* /" + label + " (jogador) group remove (tipo)",
                            "§c* /" + label + " (jogador) group list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) group add (tipo) [tempo].");
                            return;
                        }

                        GroupType type = GroupType.fromName(args[3]);

                        if (type == null) {
                            sender.send("§cO grupo \"" + args[3] + "\" não foi encontrado.");
                            return;
                        }

                        if (type.equals(GroupType.DEFAULT)) {
                            sender.send("§cO grupo padrão não pode ser atribuído neste jogador.");
                            return;
                        }

                        if (account.hasOnlyGroup(type)) {
                            sender.send("§cO jogador " + account.getNickname() + " já tem o grupo " + type.getColoredName() + "§c.");
                            return;
                        }

                        if (sender.isPlayer()) {
                            if (!staff.hasGroup(type)) {
                                sender.send("§cVocê não pode atribuir um grupo maior que o seu atual.");
                                return;
                            }

                            if (staff.getGroup().getType().equals(type)) {
                                sender.send("§cVocê não pode atribuir o seu grupo atual para outro jogador.");
                                return;
                            }
                        }

                        long expiresAt = -1L;
                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        Group group = Group.builder()
                                .id(type.name())
                                .author(sender.getId())
                                .assignment(sender.isPlayer() ? Assignment.STAFF : Assignment.CONSOLE)
                                .expiresAt(expiresAt)
                                .build();

                        account.setGroup(group);

                        sender.send("§aO grupo " + group.getName() + " foi atribuído na conta de " + account.getNickname() + ".");
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) group remove (tipo)");
                            return;
                        }

                        GroupType type = GroupType.fromName(args[3]);

                        if (type == null) {
                            sender.send("§cO grupo \"" + args[3] + "\" não foi encontrado.");
                            return;
                        }

                        if (type.equals(GroupType.DEFAULT)) {
                            sender.send("§cO grupo padrão não pode ser removido deste jogador.");
                            return;
                        }

                        if (!account.hasOnlyGroup(type)) {
                            sender.send("§cO jogador não possui o grupo " + type.getName() + "!");
                            return;
                        }

                        if (sender.isPlayer() && (!staff.hasGroup(type) || !staff.hasGroup(account.getGroup().getType()))) {
                            sender.send("§cVocê não pode remover o grupo " + type.getName() + " do jogador " + account.getNickname() + "!");
                            return;
                        }

                        account.removeGroup(type.name());

                        sender.send("§eO grupo " + type.getName() + " foi removido da conta de " + account.getNickname() + "!");
                        break;
                    }

                    case "list": {
                        sender.send("",
                                "§aLista de grupos:");

                        account.getGroupData().getOrderedGroups().forEach(group ->
                                sender.send("§aRank: §f" + group.getName(),
                                        " §7Autor: " + group.getAuthorName(),
                                        " §7Atribuído em " + DateUtil.getSimpleDate(group.getCreatedAt()),
                                        " §7§o" + group.getAssignment().getMessage()
                                ));

                        break;
                    }
                }
                break;
            }

            case "permission": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " permission:",
                            "§c* /" + label + " (jogador) permission add (chave) [tempo]",
                            "§c* /" + label + " (jogador) permission remove (chave)",
                            "§c* /" + label + " (jogador) permission list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) permission add (chave) [tempo]");
                            return;
                        }

                        String key = args[3];

                        if (account.hasPermission(key)) {
                            sender.send("§cO jogador " + account.getNickname() + " já tem a permissão \"" + key + "\"!");
                            return;
                        }

                        long expiresAt = -1L;
                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        account.setPermission(new Permission(key.toLowerCase(), sender.getId(), expiresAt));

                        sender.send("§aA permissão \"" + key.toLowerCase() + "\" foi adicionada na conta de " + account.getNickname() + "!");
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) permission remove (chave).");
                            return;
                        }

                        String key = args[3];

                        if (!account.hasPermission(key)) {
                            sender.send("§cO jogador " + account.getNickname() + " não possui a permissão \"" + key + "\".");
                            return;
                        }

                        account.removePermission(key);

                        sender.send("§eA permissão \"§b" + key + "§e\" foi removida da conta de " + account.getNickname() + "!");
                        break;
                    }

                    case "list": {
                        List<String> keys = account.getPermissionsKeys();

                        if (keys.isEmpty()) {
                            sender.send("§cNão há permissões disponíveis.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aPermissões (" + keys.size() + "): ");

                        int index = 1;
                        boolean end = false;
                        for (String key : keys) {
                            if (index >= keys.size())
                                end = true;

                            builder.append("§f").append(key).append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }
                }
                break;
            }

            case "packet": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " packet:",
                            "§c* /" + label + " (jogador) packet add (nome/id)",
                            "§c* /" + label + " (jogador) packet remove (nome/id)",
                            "§c* /" + label + " (jogador) packet list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) packet add (nome/id).");
                            return;
                        }

                        PacketBuilder packet = PacketCacheLoader.fromNameOrId(args[3]);

                        if (packet == null) {
                            sender.send("§cO pacote solicitado não foi encontrado.");
                            return;
                        }

                        if (account.hasPacket(packet)) {
                            sender.send("§cO jogador " + account.getName() + " já possui o pacote " + packet.getColoredName() + "§c!");
                            return;
                        }

                        account.setPacket(packet);

                        // Rodar os comandos de benefícios
                        packet.getBenefits().getGiveCommands()
                                .forEach(command -> ProxyServer.getInstance().getPluginManager().dispatchCommand(
                                        ProxyServer.getInstance().getConsole(),
                                        command.replace("{player}", account.getName())));

                        account.send("§aO pacote " + packet.getColoredName() + "§a foi ativado em sua conta.");

                        sender.send("§aVocê ativou o pacote " + packet.getColoredName() + "§a na conta de " + account.getName() + ".");

                        log(sender.getName() + " ativou o pacote " + packet.getName() + " na conta de " + account.getName());
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) packet remove (nome/id).");
                            return;
                        }

                        PacketBuilder packet = PacketCacheLoader.fromNameOrId(args[3]);

                        if (packet == null) {
                            sender.send("§cO pacote solicitado não foi encontrado.");
                            return;
                        }

                        if (!account.hasPacket(packet)) {
                            sender.send("§cO jogador " + account.getName() + " não possui o pacote " + packet.getColoredName() + "§c!");
                            return;
                        }

                        account.removePacket(packet);

                        // Rodar os comandos de benefícios
                        packet.getBenefits().getRemoveCommands()
                                .forEach(command -> ProxyServer.getInstance().getPluginManager().dispatchCommand(
                                        ProxyServer.getInstance().getConsole(),
                                        command.replace("{player}", account.getName())));

                        account.send("§cO pacote " + packet.getColoredName() + "§c foi removido da sua conta.");

                        sender.send("§eVocê removeu o pacote " + packet.getColoredName() + "§e da conta de " + account.getName() + ".");

                        log(sender.getName() + " removeu o pacote " + packet.getName() + " da conta de " + account.getName());
                        break;
                    }

                    case "list": {
                        List<PacketBuilder> packets = account.getPacketsBuilders();

                        if (packets.isEmpty()) {
                            sender.send("§cNenhum pacote foi adquirido até o momento.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aPacotes adquiridos: ");

                        int index = 1;
                        boolean end = false;
                        for (PacketBuilder packet : packets) {
                            if (index >= packets.size())
                                end = true;

                            builder.append("§f")
                                    .append(packet.getName()).append(" (").append(packet.id()).append(")")
                                    .append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }
                }

                break;
            }

            case "tag": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " tag:",
                            "§c* /" + label + " (jogador) tag add (nome) [tempo]",
                            "§c* /" + label + " (jogador) tag remove (nome)",
                            "§c* /" + label + " (jogador) tag list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) tag add (nome) [tempo].");
                            return;
                        }

                        TagBuilder tag = TagCacheLoader.from(args[3]);

                        if (tag == null || !tag.isCategory(TagCategory.EXCLUSIVE)) {
                            sender.send("§cA tag solicitada não foi encontrada ou não é exclusiva.");
                            return;
                        }

                        if (tag.has(account)) {
                            sender.send("§cO jogador " + account.getNickname() + " já possui a tag " + tag.getColoredName() + "§c.");
                            return;
                        }

                        long expiresAt = -1L;
                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        account.setPermission(new Permission(tag.getPermission(), sender.getId(), expiresAt));

                        sender.send("§aVocê atribuiu a tag " + tag.getColoredName() + "§a na conta de " + account.getName() + ".");

                        log(sender.getName() + " atribuiu a tag " + tag.getName() + " para " + account.getName());
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) tag remove (nome).");
                            return;
                        }

                        TagBuilder tag = TagCacheLoader.from(args[3]);

                        if (tag == null || !tag.isCategory(TagCategory.EXCLUSIVE)) {
                            sender.send("§cA tag solicitada não foi encontrada ou não é exclusiva.");
                            return;
                        }

                        if (!account.hasPermission(tag.getPermission())) {
                            sender.send("§cO jogador " + account.getNickname() + " não possui a tag " + tag.getColoredName() + "§c.");
                            return;
                        }

                        account.removePermission(tag.getPermission());

                        sender.send("§eA tag " + tag.getColoredName() + "§e foi removida da conta de " + account.getName() + ".");

                        log(sender.getName() + " removeu a tag " + tag.getName() + " da conta de " + account.getName());
                        break;
                    }

                    case "list": {
                        List<TagBuilder> tagList = TagCacheLoader.getBuilders()
                                .stream()
                                .filter(tag -> account.hasPermission(tag.getPermission()))
                                .collect(Collectors.toList());

                        if (tagList.isEmpty()) {
                            sender.send("§cNenhuma tag foi adquirida até o momento.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aTags adquiridas: ");

                        int index = 1;
                        boolean end = false;
                        for (TagBuilder tag : tagList) {
                            if (index >= tagList.size())
                                end = true;

                            builder.append(tag.getColoredName()).append("§f").append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }
                }

                break;
            }

            case "clantag": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " clantag:",
                            "§c* /" + label + " (jogador) clantag add (nome) [tempo]",
                            "§c* /" + label + " (jogador) clantag remove (nome)",
                            "§c* /" + label + " (jogador) clantag list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) clantag add (nome) [tempo].");
                            return;
                        }

                        ClanTagBuilder tag = ClanTagCacheLoader.fromName(args[3]);

                        if (tag == null || tag.isCategory(ClanTagCategory.CLAN)) {
                            sender.send("§cA tag solicitada não foi encontrada ou não é para jogadores.");
                            return;
                        }

                        if (account.hasClanTag(tag)) {
                            sender.send("§cO jogador " + account.getNickname() + " já possui a clã tag " + tag.getColoredName() + "§c.");
                            return;
                        }

                        long expiresAt = -1;
                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        account.setPermission(new Permission(tag.getPermission(), sender.getId(), expiresAt));

                        sender.send("§aVocê atribuiu a clã tag " + tag.getColoredName() + "§a na conta de " + account.getName() + ".");

                        log(sender.getName() + " atribuiu a clã tag " + tag.getName() + " para " + account.getName());
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) clantag remove (nome).");
                            return;
                        }

                        ClanTagBuilder tag = ClanTagCacheLoader.fromName(args[3]);

                        if (tag == null || tag.isCategory(ClanTagCategory.CLAN)) {
                            sender.send("§cA tag solicitada não foi encontrada ou não é para jogadores.");
                            return;
                        }

                        if (!account.hasClanTag(tag)) {
                            sender.send("§cO jogador " + account.getNickname() + " não possui a clã tag " + tag.getColoredName() + "§c.");
                            return;
                        }

                        account.removePermission(tag.getPermission());

                        sender.send("§eVocê removeu a clã tag " + tag.getColoredName() + "§e da conta de " + account.getName() + ".");

                        log(sender.getName() + " removeu a clã tag " + tag.getName() + " de " + account.getName());
                        break;
                    }

                    case "list": {
                        List<ClanTagBuilder> tagList = account.getClanTags();

                        if (tagList.isEmpty()) {
                            sender.send("§cNenhuma clã tag foi adquirida até o momento.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aClã tags adquiridas: ");

                        int index = 1;
                        boolean end = false;
                        for (ClanTagBuilder tag : tagList) {
                            if (index >= tagList.size())
                                end = true;

                            builder.append(tag.getColoredName()).append("§f").append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }
                }

                break;
            }

            case "medal": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " medal:",
                            "§c* /" + label + " (jogador) medal add (nome) [tempo]",
                            "§c* /" + label + " (jogador) medal remove (nome)",
                            "§c* /" + label + " (jogador) medal list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) medal add (nome) [tempo].");
                            return;
                        }

                        Medal medal = MedalCacheLoader.fromName(args[3]);

                        if (medal == null) {
                            sender.send("§cA medalha solicitada não foi encontrada.");
                            return;
                        }

                        if (account.hasMedal(medal)) {
                            sender.send("§cO jogador " + account.getName() + " já possui a medalha " + medal.getColoredName() + "§c.");
                            return;
                        }

                        long expiresAt = -1L;
                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        account.setPermission(new Permission(medal.getPermission(), sender.getId(), expiresAt));

                        sender.send("§aVocê atribuíu a medalha " + medal.getColoredName() + "§a na conta de " + account.getName());

                        log(sender.getName() + " atribuiu a medalha " + medal.getName() + " na conta de " + account.getName());
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) medal remove (nome).");
                            return;
                        }

                        Medal medal = MedalCacheLoader.fromName(args[3]);

                        if (medal == null) {
                            sender.send("§cA medalha solicitada não foi encontrada.");
                            return;
                        }

                        if (!account.hasPermission(medal.getPermission())) {
                            sender.send("§cO jogador " + account.getName() + " não possui a medalha " + medal.getColoredName() + "§c.");
                            return;
                        }

                        account.removePermission(medal.getPermission());

                        sender.send("§aVocê removeu a medalha " + medal.getColoredName() + "§a da conta de " + account.getName());

                        log(sender.getName() + " removeu a medalha " + medal.getName() + " da conta de " + account.getName());
                        break;
                    }

                    case "list": {
                        Set<Medal> medals = account.getMedals();

                        if (medals.isEmpty()) {
                            sender.send("§cNenhuma medalha foi adquirida até o momento.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aMedalhas adquiridas: ");

                        int index = 1;
                        boolean end = false;
                        for (Medal medal : medals) {
                            if (index >= medals.size())
                                end = true;

                            builder.append(medal.getColoredName()).append("§f").append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }
                }
                break;
            }
        }
    }

    protected void sendProfileInformation(CommandSender sender, Account account) {
        sender.send("",
                "§aUsuário: §f" + account.getName(),
                "§aTipo de conta: §f" + (account.isOriginal() ? "Original" : "Pirata"),
                "§aPrimeiro login: §f" + DateUtil.getSimpleDate(account.getCreatedAt()),
                "§aÚltimo login: §f" + DateUtil.getSimpleDate(account.getLastJoin()));

        account.getGroupData().getOrderedGroups().forEach(group -> sender.send("§aRank: §f" + group.getName(),
                " §7Atribuído em " + DateUtil.getSimpleDate(group.getCreatedAt()),
                " §7§o" + group.getAssignment().getMessage()));

        GeographyBuilder geography = account.getGeography();

        if (geography.isValid())
            sender.send("§aLocalização:",
                    " §7País: " + geography.getCountry(),
                    " §7Estado: " + geography.getRegion(),
                    " §7Cidade: " + geography.getCity(),
                    " §7ASN: " + geography.getOrganization());
    }

    protected void sendSubCommandList(CommandSender sender, String label) {
        sender.send("§cUso do /" + label + ":");

        subCommandList.forEach(subCommand -> sender.send("§c* /" + label + " (jogador) " + subCommand));
    }
}
