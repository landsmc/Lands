package net.server.lands.engine.bukkit.service.menu.server.report;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.report.Report;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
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
    public void build() {
        clear();

        Profile profile = Engine.getProfileData().of(report.getSuspect(), false);

        if (profile == null) {
            report.cancel();

            addErrorButton("§cErro ao localizar o jogador...");
        } else {

            add(13, Item.of(Material.SKULL_ITEM, 3, "§a#" + report.getId() + " " + profile.getNickname(),
                            "§fPrimeiro login: §7" + DateUtil.getSimpleDate(profile.getCreatedAt()))
                    .skullByBase64(profile.getSkin().getValue()));

            add(20, Item.of(Material.ENDER_PEARL, "§aIr até o jogador",
                            "§eClique para teleportar.")
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        new ProfileCommandProcessMessage(getPlayer().getUniqueId(),
                                "go " + profile.getName(),
                                ProfileCommandProcessMessage.CommandServerType.PROXY)
                                .submit();
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
