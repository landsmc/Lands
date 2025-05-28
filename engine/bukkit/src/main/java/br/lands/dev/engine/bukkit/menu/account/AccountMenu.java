package br.lands.dev.engine.bukkit.menu.account;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.account.friend.FriendMenu;
import br.lands.dev.engine.bukkit.menu.account.stats.StatsMenu;
import br.lands.dev.engine.bukkit.menu.account.toggle.ToggleMenu;
import br.lands.dev.engine.bukkit.menu.server.skin.SkinMenu;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class AccountMenu extends Menu {

    private final Account account;

    public AccountMenu(Player player) {
        super(player, "Meus dados", 5);

        this.account = Engine.getAccountController().of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        add(2, 5, Item.of(Material.SKULL_ITEM, 3, "§aInformações",
                        "§7Rank: " + account.getGroup().getColoredName(),
                        "§7Primeiro login: " + DateUtil.getSimpleDate(account.getCreatedAt()),
                        "§7Último login: " + DateUtil.getSimpleDate(account.getLastJoin()))
                .skullByBase64(account.getSkin().getValue()));

        add(4, 3, Item.of(Material.ITEM_FRAME, "§aSkin",
                        "§7Veja informações da sua skin,",
                        "§7e acesse a biblioteca de skins.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new SkinMenu(getPlayer(), this).build();
                }));

        add(4, 4, Item.of(Material.PAPER, "§aEstatísticas",
                        "§7Veja o seu desempenho",
                        "§7nos modos de jogo.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new StatsMenu(getPlayer(), getPlayer().getUniqueId(), this).build();
                }));

        add(4, 5, Item.of(Material.DOUBLE_PLANT, "§aMedalhas",
                        "§7Veja as suas medalhas,",
                        "§7e selecione uma para usar.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    close();
                    sound(MenuSound.DONE);

                    new AccountCommandProcessMessage(getPlayer().getUniqueId(), "medal", AccountCommandProcessMessage.CommandServerType.PROXY).submit();
                }));

        add(4, 6, Item.of(Material.DIODE, "§aPreferências",
                        "§7Customize a sua experiência",
                        "§7em nossos servidores.",
                        "",
                        "§eClique para editar.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new ToggleMenu(account, this).build();
                }));

        add(4, 7, Item.of(Material.COOKIE, "§aAmigos",
                        "§7Veja os amigos que",
                        "§7você fez no servidor.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new FriendMenu(getPlayer(), this).build();
                }));

        show();
    }
}
