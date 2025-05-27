package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import br.lands.dev.engine.api.report.Report;
import br.lands.dev.engine.api.report.objects.ReportReason;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.command.annotation.Completer;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import br.lands.dev.engine.util.list.cooldown.CooldownType;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class ReportCommand implements CommandInheritor {

    @Completer(name = "report", subCommands = {"reportar", "denunciar"})
    public List<String> reportCompleter(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    @Command(name = "report", aliases = {"reportar", "denunciar"})
    public void report(ProxyCommandContext context) {
        Account account = context.getAccount();

        // Verificando se não está proibido de denunciar
        if (account.hasPunishment(PunishmentCategory.MUTE, PunishmentReason.REPORT)) {
            account.send("§cVocê está restringido de denunciar outros jogadores. Saiba mais em: §e" + Constant.SERVER_DISCORD);
            return;
        }

        if (account.hasCooldown(CooldownType.REPORT_SEND)) {
            account.send("§cAguarde " + account.getCooldownTime(CooldownType.REPORT_SEND) + " para denunciar novamente.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length <= 1) {
            account.send("§cUso: /" + context.getLabel() + " (jogador) (motivo).");
            return;
        }

        ProxiedPlayer target = context.getPlayer(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (account.getId().equals(target.getUniqueId())) {
            account.send(SAME_SENDER);
            return;
        }

        String reasonText = context.getMessage(1, args);

        Report report = Engine.getReportData().has(target.getUniqueId())
                ? Engine.getReportData().of(target.getUniqueId())
                : new Report(target.getUniqueId());

        ReportReason reason = new ReportReason(account.getId(), reasonText);

        report.addReason(reason);

        account.send("§aVocê denunciou " + target.getName() + " por \"" + reasonText + "\".");

        sendStaffNotify(report, account, reason);

        if (!account.isStaffer())
            account.setCooldown(CooldownType.REPORT_SEND, TimeUnit.SECONDS.toMillis(15));
    }

    @Completer(name = "report", subCommands = {"reportar", "denunciar"})
    public List<String> completer(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    protected void sendStaffNotify(Report report, Account victim, ReportReason reason) {
        TextComponent message = new TextComponent("\n");

        message.addExtra(" §cReportado: §f" + report.getName());
        message.addExtra("\n §6Motivo: §f" + reason.getReason());
        message.addExtra("\n §eServidor: §f" + report.getServer().getNameAndId());
        message.addExtra("\n §aQuem enviou: §f" + victim.getNickname());

        TextComponent goMessage = new TextComponent(" §b§lCLIQUE AQUI");
        goMessage.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/go " + report.getName()));

        message.addExtra("\n");
        message.addExtra(goMessage);
        message.addExtra("§e para teleportar-se.");
        message.addExtra("\n");

        Engine.getProfileController().send(profile -> profile.isStaffer() && profile.getToggle().isReportNotifyEnabled(), message);
    }
}
