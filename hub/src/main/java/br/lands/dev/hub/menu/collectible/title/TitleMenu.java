package br.lands.dev.hub.menu.collectible.title;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.api.title.cache.TitleCacheLoader;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.util.Util;
import org.bukkit.Material;

import java.util.Comparator;
import java.util.List;

public class TitleMenu extends Menu {

    private final Account account;

    public TitleMenu(Account account, Menu last) {
        super(account.player(), "Títulos", last, 5, 14);

        this.account = account;
    }

    @Override
    public void build() {
        clear();

        List<Title> titles = TitleCacheLoader.find()
                .stream()
                .sorted((a, b) -> {
                    if (a.isEmpty() && !b.isEmpty())
                        return -1;
                    else if (!a.isEmpty() && b.isEmpty())
                        return 1;
                    else
                        return a.getName().compareToIgnoreCase(b.getName());
                }).toList();

        if (titles.isEmpty())
            addErrorButton(22, "§cNão há títulos.");
        else {

            page(titles, 10, (title, slot) -> {

                boolean has = title.has(account),
                        isUsing = account.isUsingTitle(title);

                boolean isEmpty = title.isEmpty();

                Item icon = Item.of(isEmpty ? Material.BARRIER : Material.PAPER, getColorByToggle(has || isUsing) + title.getName());

                if (isEmpty)
                    icon.lore(isUsing ? "§cSelecionado." : "§eClique para remover.");
                else
                    icon.lore("",
                            "§7Prévia:",
                            Util.color(title.getText(account)),
                            "",
                            !has ? "§cVocê não possui." : isUsing ? "§cSelecionado." : "§eClique para selecionar.");

                add(slot, icon.click(event -> {

                    if (!has || isUsing) {
                        sound(MenuSound.ERROR);
                        return;
                    }

                    close();
                    sound(MenuSound.SUCCESS);

                    getPlayer().performCommand("title " + title.id());
                }));

            });
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
