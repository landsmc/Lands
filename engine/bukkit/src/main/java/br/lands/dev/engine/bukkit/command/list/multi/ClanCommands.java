package br.lands.dev.engine.bukkit.command.list.multi;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import br.lands.dev.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import br.lands.dev.engine.api.clan.metadata.tag.enums.ClanTagStyle;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.event.list.account.objects.AccountTagChangeEvent;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.clan.display.ClanDisplay;

import java.util.Arrays;
import java.util.List;

public class ClanCommands implements CommandInheritor {

    @Command(name = "clantag")
    public void clanTagCmd(BukkitCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send("§cVocê não faz parte de um clã.");
            return;
        }

        if (account.getClan().isStyle(ClanTagStyle.FIXED)) {
            account.send("§cO estilo do seu clã é fixo, portanto, não pode usar uma clã tag especial.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            sendClanTags(account);
            return;
        }

        ClanTagBuilder tag = ClanTagCacheLoader.fromName(args[0]);

        if (tag == null || !tag.has(account)) {
            account.send("§cA clã tag não foi encontrada ou você não a possui.");
            return;
        }

        if (account.isUsingClanTag(tag.id())) {
            account.send("§cVocê já está usando a clã tag " + tag.getColoredName() + "§c.");
            return;
        }

        account.setClanTag(tag);

        account.send("§aA clã tag " + tag.getColoredName() + "§a foi selecionada.");

        new AccountTagChangeEvent(account, account.getOldTag(), account.getTag()).call();
    }

    protected void sendClanTags(Account account) {
        List<ClanTagBuilder> tags = account.getClanTags();

        int index = 1;
        boolean end = false;

        TextComponent message = new TextComponent("§aSuas clã tags: ");

        for (ClanTagBuilder tag : tags) {
            if (index >= tags.size())
                end = true;

            message.addExtra(createClanTagComponent(account, tag, end));
            index++;
        }

        account.send(message);
    }

    protected TextComponent createClanTagComponent(Account account, ClanTagBuilder tag, boolean end) {
        TextComponent message = new TextComponent(tag.getColoredName());

        message.addExtra("§f" + (end ? "." : ", "));

        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                tag.getColoredName()
                        + "\n\n" + (account.isUsingClanTag(tag.id()) ? "§cSelecionada." : "§eClique para selecionar.")
        )));

        message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/clantag " + tag.id()));

        return message;
    }

    @Command(name = "clandisplay")
    public void clanDisplayCmd(BukkitCommandContext context) {
        Account account = context.getAccount();

        if (!account.hasClan()) {
            account.send("§cVocê não faz parte de um clan.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " (tipo).");
            return;
        }

        ClanDisplay display = Arrays.stream(ClanDisplay.values())
                .filter(search -> search.name().equalsIgnoreCase(args[0]))
                .findFirst()
                .orElse(null);

        if (display == null) {
            account.send("§cO display solicitado não foi encontrado.");
            return;
        }

        if (account.isUsingDisplay(display)) {
            account.send("§cVocê já está usando o display " + display.name() + ".");
            return;
        }

        account.setClanDisplay(display);

        account.send("§aO display '" + display.name() + "' foi selecionado.");

        new AccountTagChangeEvent(account, account.getOldTag(), account.getTag()).call();
    }
}
