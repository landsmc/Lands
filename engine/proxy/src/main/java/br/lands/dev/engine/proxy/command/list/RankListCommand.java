package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.member.objects.elo.Elo;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.util.Util;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;

public class RankListCommand implements CommandInheritor {

    @Command(
            name = "ranks",
            aliases = {"ranklist", "elos"}
    )
    public void rankList(ProxyCommandContext context) {

        Account account = context.getAccount();

        TextComponent message = new TextComponent("§aRanks: ");

        int index = 0;
        boolean end = false;
        for (Elo elo : Elo.values()) {

            if (index >= Elo.values().length)
                end = true;

            message.addExtra(createRankComponent(elo, end));

            index++;
        }

        account.send(message);
    }

    protected TextComponent createRankComponent(Elo elo, boolean end) {

        TextComponent component = new TextComponent(elo.getColoredSymbol());

        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                "§fRank: " + elo.getColoredName()
                + "\n§fXP necessário: §b" + Util.formatNumber(elo.getMinXp())
        )));

        component.addExtra("§f" + (end ? "." : ", "));

        return component;
    }
}
