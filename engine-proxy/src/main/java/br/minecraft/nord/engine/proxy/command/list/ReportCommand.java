package br.minecraft.nord.engine.proxy.command.list;

import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.api.punishment.Punishment;
import br.minecraft.nord.engine.api.punishment.enums.PunishmentCategory;
import br.minecraft.nord.engine.api.punishment.enums.PunishmentReason;
import br.minecraft.nord.engine.api.report.Report;
import br.minecraft.nord.engine.api.report.objects.ReportReason;
import br.minecraft.nord.engine.command.CommandInheritor;
import br.minecraft.nord.engine.command.annotation.Command;
import br.minecraft.nord.engine.command.annotation.Completer;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.proxy.command.structure.ProxyCommandContext;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class ReportCommand implements CommandInheritor {

    @Command(name = "report", aliases = {"reportar", "denunciar"})
    public void report(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        // Verificando se não está proibido de denunciar
        Punishment punishment = profile.getPunishment(PunishmentCategory.MUTE);

        if (punishment != null && punishment.isReason(PunishmentReason.REPORT)) {
            profile.send("§cVocê está restringido de denunciar outros jogadores. Saiba mais em: §e" + Constant.SERVER_DISCORD);
            return;
        }

        if (profile.hasCooldown(Constant.REPORT_COMMAND_COOLDOWN_KEY)) {
            profile.send("§cAguarde " + profile.getCooldownTime(Constant.REPORT_COMMAND_COOLDOWN_KEY) + " para denunciar outro jogador novamente.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length <= 1) {
            profile.send("§cUso: /" + context.getLabel() + " (jogador) (motivo).");
            return;
        }

        ProxiedPlayer target = context.getPlayer(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

//
//        if (profile.getId().equals(target.getUniqueId())) {
//            profile.send(SAME_SENDER);
//            return;
//        }

        String reasonText = context.getMessage(1, args);

        Report report = Engine.getReportData().has(target.getUniqueId())
                ? Engine.getReportData().of(target.getUniqueId())
                : new Report(target.getUniqueId());

        ReportReason reason = new ReportReason(profile.getId(), reasonText);

        report.addReason(reason);

        profile.send("§aVocê denunciou " + target.getName() + " por \"" + reasonText + "\".");

        sendStaffNotify(report, profile, reason);

        if (!profile.isStaffer())
            profile.setCooldown(Constant.REPORT_COMMAND_COOLDOWN_KEY, TimeUnit.SECONDS.toMillis(15));
    }

    @Completer(name = "report", subCommands = {"reportar", "denunciar"})
    public List<String> completer(ProxyCommandContext context) {
        return getNameCompleterList(context, context.getPlayersNames());
    }

    protected void sendStaffNotify(Report report, Profile victim, ReportReason reason) {
        TextComponent message = new TextComponent("\n");

        TextComponent goMessage = new TextComponent("§a§lCLIQUE PARA IR ATÉ O JOGADOR");
        goMessage.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/go " + report.getName()));

        message.addExtra("   §e§lNOVA DENÚNCIA   \n\n");
        message.addExtra("§fAcusado: §7" + report.getName());
        message.addExtra("\n§fVítima: §7" + victim.getName());
        message.addExtra("\n§fMotivo: §7" + reason.getReason() + "\n\n");
        message.addExtra(goMessage);
        message.addExtra("\n");

        Engine.getProfileController().send(profile -> profile.isStaffer() && profile.getToggle().isReportNotifyEnabled(), message);
    }
}
