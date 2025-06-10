package br.lands.dev.hub.menu.collectible;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.api.title.cache.TitleCacheLoader;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.menu.collectible.title.TitleMenu;
import br.lands.dev.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

public class CollectibleMenu extends Menu {

    private final HubMember member;

    private final Account account;

    public CollectibleMenu(Player player) {
        super(player, "Colecionáveis", 5);

        User user = (User) User.of(player.getUniqueId());

        this.member = user.getMember();

        this.account = user.getAccount();
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cOs seus dados não foram carregados.");
        else {

            add(4, 5, buildTitle());
        }

        show();
    }

    protected Item buildTitle() {
        int current = account.getTitles().size() + 1,
                total = TitleCacheLoader.count();

        int percentage = Util.percentage(current, total);

        return Item.of(Material.BOOK_AND_QUILL, "§aTítulos",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Um título que ficará",
                        "§7sobre a sua cabeça",
                        "",
                        "§7Selecionado: §a" + (account.getTitle().isEmpty() ? "Nenhum" : account.getTitle().getName()),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new TitleMenu(account, this).build();
                });
    }
}
