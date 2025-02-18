package net.server.lands.engine.bukkit.menu.server.report;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.report.Report;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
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

        Profile profile = Engine.getProfileData().of(report.getSuspect(), false);

        if (profile == null) {
            report.cancel();

            addErrorButton("§cErro ao localizar o jogador...");
        } else {

            addItem(13, Item.of(Material.SKULL_ITEM, 3, "§a#" + report.getId() + " " + profile.getNickname(),
                            "§fPrimeiro login: §7" + DateUtil.getSimpleDate(profile.getCreatedAt()))
                    .skullByBase64(profile.getSkin().getValue()));


        }

        if (isReturnable())
            addBackButton();

        display();
    }
}
