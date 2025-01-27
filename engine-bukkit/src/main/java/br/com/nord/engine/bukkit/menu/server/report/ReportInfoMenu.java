package br.com.nord.engine.bukkit.menu.server.report;

import br.com.nord.engine.Engine;
import br.com.nord.engine.api.report.Report;
import br.com.nord.engine.bukkit.api.menu.Menu;
import br.com.nord.engine.bukkit.api.menu.item.Item;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ReportInfoMenu extends Menu {

    private final Report report;

    public ReportInfoMenu(Player player, Report report, Menu last) {
        super(player, "Denúncia: " + report.getName(), last, 5, 14);

        this.report = report;
    }

    @Override
    public void handle() {
        clear();

        Profile profile = Engine.getProfileData().of(report.getId(), false);

        if (profile == null) {
            report.cancel();

            addErrorButton("§cErro ao localizar o jogador...");
        } else {

            addItem(13, Item.of(Material.SKULL_ITEM, 3, "§a#" + report.id() + " " + profile.getNickname(),
                            "§fPrimeiro login: §7" + DateUtil.getSimpleDate(profile.getCreatedAt()))
                    .skullByBase64(profile.getSkin().getValue()));


        }

        if (isReturnable())
            addBackButton();

        display();
    }
}
