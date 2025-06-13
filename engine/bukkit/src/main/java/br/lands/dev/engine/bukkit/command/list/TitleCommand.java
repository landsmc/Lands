package br.lands.dev.engine.bukkit.command.list;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.api.title.cache.TitleCacheLoader;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.util.title.account.handler.TitleHandler;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.server.enums.ServerType;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.List;

public class TitleCommand implements CommandInheritor {

    @Command(
            name = "title",
            aliases = {"titulo"}
    )
    public void title(BukkitCommandContext context) {

        Account account = context.getAccount();

        if (!account.getServerType().isLobby())  {
            account.send("§cOs títulos funcionam apenas nos lobbies.");
            return;
        }

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendTitles(account);
            return;
        }

        String search = context.getMessage(0, args).trim();

        Title title = TitleCacheLoader.find(search);

        if (title == null) {
            account.send("§cO título solicitado não foi encontrado.");
            return;
        }

        if (title.isEmpty() && account.isUsingTitle(title)) {
            account.send("§cVoce não está usando nenhum título.");
            return;
        }

        if (!account.hasTitle(title)) {
            account.send("§cVocê não possui este título.");
            return;
        }

        if (account.isUsingTitle(title)) {
            account.send("§cVocê já está usando o título " + title.getName() + "!");
            return;
        }

        account.setTitle(title);

        TitleHandler.save(player, title);

        account.send(!title.isEmpty()
                ? "§aO título " + title.getColoredName() + "§a foi selecionado."
                : "§cVocê retirou o seu título.");
    }

    protected void sendTitles(Account account) {

        List<Title> titles = account.getTitles();

        if (titles.isEmpty()) {
            account.send("§cVocê não possui nenhum título!");
            return;
        }

        TextComponent message = new TextComponent("§aSeus títulos: ");

        int index = 1;
        boolean end = false;

        for (Title title : titles) {
            if (index >= titles.size())
                end = true;

            message.addExtra(createTitleInfo(account, title));
            message.addExtra("§f" + (end ? "." : ", "));

            index++;
        }

        account.send(message);
    }

    protected TextComponent createTitleInfo(Account account, Title title) {
        TextComponent message = new TextComponent(title.getColoredName());

        TagBuilder tag = account.getTag();

        String hoverText = "§7Prévia:"
                + "\n\n" + title.getText(account)
                + "\n" + tag.getByPrefix(account.getTagPrefix()) + account.getNickname()
                + "\n\n"
                + (account.isUsingTitle(title) ? "§cSelecionado." : "§eClique para selecionar.");

        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(hoverText)));
        message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/title " + title.id()));

        return message;
    }
}
