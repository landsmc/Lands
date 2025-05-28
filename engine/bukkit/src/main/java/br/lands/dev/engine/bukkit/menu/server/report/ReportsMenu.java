package br.lands.dev.engine.bukkit.menu.server.report;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.report.Report;
import br.lands.dev.engine.api.report.objects.ReportReason;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class  ReportsMenu extends Menu {

    public ReportsMenu(Player player) {
        super(player, "Lista de denúncias", 5, 21);
    }

    @Override
    public void build() {
        clear();

        List<Report> list = Engine.getReportData().list();

        if (list == null || list.isEmpty())
            addErrorButton("§cNão há denúncias...");
        else {
            page(list, 10, (report, slot) -> {
                Account account = Engine.getAccountData().of(report.getSuspect());

                if (account == null) return;

                ReportReason lastReason = !report.getReasons().isEmpty() ? report.getReasons().get(report.getReasons().size() - 1) : null;

                add(slot, Item.of(Material.SKULL_ITEM, 3, "§a#" + report.getId() + " " + account.getNickname(),
                                "",
                                "§fSituação atual: §7" + (report.hasReview() ? "Em análise" : "Disponível"),
                                "§fCriado em: §7" + DateUtil.getSimpleDate(report.getCreatedAt()),
                                "",
                                "§fTotal de denúncias: §7" + report.getReasons().size(),
                                "§fÚltima denúncia: §7" + (lastReason != null ? lastReason.getAuthorName() : "Indisponível"),
                                "",
                                "§eClique para ver mais.")
                        .skullByBase64(account.getSkin().getValue())
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ReportInfoMenu(getPlayer(), report, this).build();
                        }));
            });
        }

        addCloseButton();

        show();
    }
}
