package br.lands.dev.engine.bukkit.menu.server.report;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.report.Report;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.list.DateUtil;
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

        Account account = Engine.getAccountData().of(report.getSuspect(), false);

        if (account == null) {
            report.cancel();

            addErrorButton("§cErro ao localizar o jogador...");
        } else {

            add(13, Item.of(Material.SKULL_ITEM, 3, "§a#" + report.getId() + " " + account.getNickname(),
                            "§fPrimeiro login: §7" + DateUtil.getSimpleDate(account.getCreatedAt()))
                    .skullByBase64(account.getSkin().getValue()));

            add(20, Item.of(Material.ENDER_PEARL, "§aIr até o jogador",
                            "§eClique para teleportar.")
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        new AccountCommandProcessMessage(getPlayer().getUniqueId(),
                                "go " + account.getName(),
                                AccountCommandProcessMessage.CommandServerType.PROXY)
                                .submit();
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
