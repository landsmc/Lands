package net.server.lands.engine.proxy.command.list.multi;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.punishment.Punishment;
import net.server.lands.engine.api.punishment.enums.PunishmentCategory;
import net.server.lands.engine.api.punishment.enums.PunishmentReason;
import net.server.lands.engine.backend.data.list.api.PunishmentData;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.CommandSender;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.list.TimeUtil;

public class PunishCommands implements CommandInheritor {

    private final PunishmentData data = Engine.getPunishmentData();

    @Command(name = "punish", aliases = {"p"}, group = GroupType.TRIAL, onlyPlayer = false)
    public void punish(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length <= 4) {
            sender.send("§cUso: /" + context.getLabel() + " <categoria> <razão> <tempo> <jogador> <motivo>.");
            return;
        }

        PunishmentCategory category = PunishmentCategory.from(args[0]);

        if (category == null) {
            sender.send("§cA categoria selecionada não foi encontrada.");
            return;
        }

        PunishmentReason reason = PunishmentReason.from(args[1]);

        if (reason == null || !reason.hasCategory(category)) {
            sender.send("§cA razão selecionada não foi encontrada ou é incompatível.");
            return;
        }

        if (!TimeUtil.isValidTime(args[2])) {
            sender.send("§cO tempo informado é inválido.",
                    "§cEx: 15s - 15 segundos, 10m - 10 minutos.");
            return;
        }

        long expiresAt = TimeUtil.getTime(args[2]);

        Profile target = context.getProfile(args[3]);

        if (target == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (sender.equals(target)) {
            sender.send(SAME_SENDER);
            return;
        }

        if (target.hasPunishment(category)) {
            sender.send("§c" + target.getNickname() + " já possui uma punição em ação.");
            return;
        }

        String motive = context.getMessage(4, args);

        if (motive.isEmpty())
            motive = "Não informado";

        Punishment punishment = Punishment.builder()
                .id(target.getId())
                .author(sender.getId())
                .category(category)
                .address(target.getAddress())
                .reason(reason)
                .reasonText(motive)
                .expiresAt(expiresAt)
                .build();

        Engine.getPunishmentData().save(punishment);

        sender.send("§cVocê puniu " + target.getNickname() + " por " + reason.getName() + ".");

        if (punishment.getCategory() == PunishmentCategory.BAN && Engine.getExecutor().isOnlinePlayer(target.getId()))
            target.proxiedPlayer().disconnect(TextComponent.fromLegacyText(String.format(Constant.BAN_TEMPLATE_MESSAGE,
                    punishment.isTemporary() ? "temporariamente" : "permanentemente",
                    reason.getName(),
                    punishment.getCode())));
    }

    @Command(name = "cban", aliases = {"cheatingban"}, group = GroupType.TRIAL, onlyPlayer = false)
    public void cheatingBan(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length <= 2) {
            sender.send("§cUso: /" + context.getLabel() + " <jogador> <motivo>");
            return;
        }

        String nickname = args[0],
                reason = context.getMessage(1, args);

        ProxyServer.getInstance().getPluginManager().dispatchCommand(sender.isPlayer() ? context.getPlayer() : ProxyServer.getInstance().getConsole(),
                String.format("punish ban cheating never %s %s", nickname, reason));
    }

    @Command(name = "unpunish", aliases = {"up", "pardon"}, group = GroupType.TRIAL, onlyPlayer = false)
    public void unpunish(ProxyCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            sender.send("§cUso do " + label + ":",
                    "§c* " + label + " <jogador> <categoria>",
                    "§c* " + label + " <código>");
            return;
        }

        if (args.length == 1) {
            Punishment punishment = data.of(args[0]);

            if (punishment == null || !punishment.isValid()) {
                sender.send("§cNão foi possível encontrar a punição desejada.");
                return;
            }

            punishment.revoke(sender.getId());

            sender.send("§aVocê revogou a punição '" + punishment.getCode() + "' com sucesso.");
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (args.length == 2) {
            PunishmentCategory category = PunishmentCategory.from(args[1]);

            if (category == null) {
                sender.send("§cA categoria de punição desejada não foi encontrada.");
                return;
            }

            Punishment punishment = target.getPunishment(category);

            if (punishment == null) {
                sender.send("§cO jogador " + target.getNickname() + " não possui punições nesta categoria.");
                return;
            }

            punishment.revoke(sender.getId());

            sender.send("§aVocê revogou a punição de '" + target.getNickname() + "' com sucesso.");
        }
    }
}
