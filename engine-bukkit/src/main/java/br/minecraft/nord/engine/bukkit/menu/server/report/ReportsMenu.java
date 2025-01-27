package br.minecraft.nord.engine.bukkit.menu.server.report;

import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.api.report.Report;
import br.minecraft.nord.engine.api.report.objects.ReportReason;
import br.minecraft.nord.engine.bukkit.api.menu.Menu;
import br.minecraft.nord.engine.bukkit.api.menu.item.Item;
import br.minecraft.nord.engine.bukkit.api.menu.sound.MenuSound;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class ReportsMenu extends Menu {

    public ReportsMenu(Player player) {
        super(player, "Lista de denúncias", 5, 21);
    }

    @Override
    public void handle() {
        clear();

        List<Report> list = Engine.getReportData().list();

        if (list == null || list.isEmpty())
            addErrorButton("§cNão há denúncias...");
        else {
            buildPageItems(list, 10, (report, slot) -> {
                Profile profile = Engine.getProfileData().of(report.getId());

                if (profile == null) return;

                ReportReason lastReason = !report.getReasons().isEmpty() ? report.getReasons().get(report.getReasons().size() - 1) : null;

                addItem(slot, Item.of(Material.SKULL_ITEM, 3, "§a#" + report.id() + " " + profile.getNickname(),
                                "",
                                "§fSituação atual: §7" + (report.hasReview() ? "Em análise" : "Disponível"),
                                "§fCriado em: §7" + DateUtil.getSimpleDate(report.getCreatedAt()),
                                "",
                                "§fTotal de denúncias: §7" + report.getReasons().size(),
                                "§fÚltima denúncia: §7" + (lastReason != null ? lastReason.getAuthorName() : "Indisponível"),
                                "",
                                "§eClique para ver mais.")
                        .skullByBase64(profile.getSkin().getValue())
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ReportInfoMenu(getPlayer(), report, this).handle();
                        }));
            });
        }

        addCloseButton();

        display();
    }
}
