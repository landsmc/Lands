package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.ProxyServer;
import net.server.lands.engine.api.geography.builder.GeographyBuilder;
import net.server.lands.engine.api.packet.PacketBuilder;
import net.server.lands.engine.api.packet.cache.PacketCacheLoader;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.CommandSender;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.assignment.Assignment;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.permission.Permission;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.Arrays;
import java.util.List;

public class ProfileCommand implements CommandInheritor {

    protected final List<String> subCommandList = Arrays.asList("group", "permission", "packet");

    @Completer(name = "account", subCommands = {"acc", "profile", "perfil"})
    public List<String> completer(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Command(name = "account", aliases = {"acc", "profile", "perfil"}, onlyPlayer = false)
    public void profile(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        Profile staff = context.getProfile();

        String label = context.getLabel();

        if (args.length == 0) {

            if (sender.isPlayer())
                sendProfileInformation(sender, staff);
            else
                sendSubCommandList(sender, label);

            return;
        }

        if (sender.isPlayer() && !staff.isStaffer()) {
            sender.send("§cVocê não pode visualizar o perfíl de outros jogadores.");
            return;
        }

        Profile profile = context.getProfile(args[0]);

        if (profile == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (args.length == 1) {
            sendProfileInformation(sender, profile);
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

                        if (profile.hasOnlyGroup(type)) {
                            sender.send("§cO jogador " + profile.getNickname() + " já tem o grupo " + type.getColoredName() + "§c.");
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

                        profile.setGroup(group);

                        sender.send("§aO grupo " + group.getName() + " foi atribuído na conta de " + profile.getNickname() + ".");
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

                        if (!profile.hasOnlyGroup(type)) {
                            sender.send("§cO jogador não possui o grupo " + type.getName() + "!");
                            return;
                        }

                        if (sender.isPlayer() && (!staff.hasGroup(type) || !staff.hasGroup(profile.getGroup().getType()))) {
                            sender.send("§cVocê não pode remover o grupo " + type.getName() + " do jogador " + profile.getNickname() + "!");
                            return;
                        }

                        profile.removeGroup(type.name());

                        sender.send("§eO grupo " + type.getName() + " foi removido da conta de " + profile.getNickname() + "!");
                        break;
                    }

                    case "list": {
                        sender.send("",
                                "§aLista de grupos:");

                        profile.getGroupData().getOrderedGroups().forEach(group ->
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

            case "packet": {
                if (args.length == 2) {
                    sender.send("§cUso do /" + label + " packet:",
                            "§c* /" + label + " (jogador) packet set (nome/id)",
                            "§c* /" + label + " (jogador) packet remove (nome/id)",
                            "§c* /" + label + " (jogador) packet list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "set": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) packet set (nome/id).");
                            return;
                        }

                        PacketBuilder packet = PacketCacheLoader.fromNameOrId(args[3]);

                        if (packet == null) {
                            sender.send("§cO pacote solicitado não foi encontrado.");
                            return;
                        }

                        if (profile.hasPacket(packet)) {
                            sender.send("§cO jogador " + profile.getName() + " já possui o pacote " + packet.getColoredName() + "§c!");
                            return;
                        }

                        profile.setPacket(packet);

                        // Rodar os comandos de benefícios
                        packet.getBenefits().getGiveCommands()
                                .forEach(command -> ProxyServer.getInstance().getPluginManager().dispatchCommand(
                                        ProxyServer.getInstance().getConsole(),
                                        command.replace("{player}", profile.getName())));

                        profile.send("§aO pacote " + packet.getColoredName() + "§a foi ativado em sua conta.");

                        sender.send("§aVocê ativou o pacote " + packet.getColoredName() + "§a na conta de " + profile.getName() + ".");

                        log(sender.getName() + " ativou o pacote " + packet.getName() + " na conta de " + profile.getName());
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

                        if (!profile.hasPacket(packet)) {
                            sender.send("§cO jogador " + profile.getName() + " não possui o pacote " + packet.getColoredName() + "§c!");
                            return;
                        }

                        profile.removePacket(packet);

                        // Rodar os comandos de benefícios
                        packet.getBenefits().getRemoveCommands()
                                .forEach(command -> ProxyServer.getInstance().getPluginManager().dispatchCommand(
                                        ProxyServer.getInstance().getConsole(),
                                        command.replace("{player}", profile.getName())));

                        profile.send("§cO pacote " + packet.getColoredName() + "§c foi removido da sua conta.");

                        sender.send("§eVocê removeu o pacote " + packet.getColoredName() + "§e da conta de " + profile.getName() + ".");

                        log(sender.getName() + " removeu o pacote " + packet.getName() + " da conta de " + profile.getName());
                        break;
                    }

                    case "list": {
                        List<PacketBuilder> packets = profile.getPacketsBuilders();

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

                        if (profile.hasPermission(key)) {
                            sender.send("§cO jogador " + profile.getNickname() + " já tem a permissão \"" + key + "\"!");
                            return;
                        }

                        long expiresAt = -1L;
                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        profile.setPermission(new Permission(key.toLowerCase(), sender.getId(), expiresAt));

                        sender.send("§aA permissão \"" + key.toLowerCase() + "\" foi adicionada na conta de " + profile.getNickname() + "!");
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: /" + label + " (jogador) permission remove (chave).");
                            return;
                        }

                        String key = args[3];

                        if (!profile.hasPermission(key)) {
                            sender.send("§cO jogador " + profile.getNickname() + " não possui a permissão \"" + key + "\".");
                            return;
                        }

                        profile.removePermission(key);

                        sender.send("§eA permissão \"§b" + key + "§e\" foi removida da conta de " + profile.getNickname() + "!");
                        break;
                    }

                    case "list": {
                        List<String> keys = profile.getPermissionsKeys();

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
        }
    }

    protected void sendProfileInformation(CommandSender sender, Profile profile) {
        sender.send("",
                "§aUsuário: §f" + profile.getName(),
                "§aTipo de conta: §f" + (profile.isOriginal() ? "Original" : "Pirata"),
                "§aPrimeiro login: §f" + DateUtil.getSimpleDate(profile.getCreatedAt()),
                "§aÚltimo login: §f" + DateUtil.getSimpleDate(profile.getLastJoin()));

        profile.getGroupData().getOrderedGroups().forEach(group -> sender.send("§aRank: §f" + group.getName(),
                " §7Atribuído em " + DateUtil.getSimpleDate(group.getCreatedAt()),
                " §7§o" + group.getAssignment().getMessage()));

        GeographyBuilder geography = profile.getGeography();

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
