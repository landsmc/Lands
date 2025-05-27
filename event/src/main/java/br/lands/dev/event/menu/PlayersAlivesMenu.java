package br.lands.dev.event.menu;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.Util;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class PlayersAlivesMenu extends Menu {

    private final Game game;

    public PlayersAlivesMenu(Player player) {
        super(player, "Jogadores vivos", 3, 18);

        this.game = Event.getGame();
    }

    @Override
    public void build() {
        clear();

        List<User> users = game.getUsers().stream().toList();

        if (users.isEmpty())
            addErrorButton("§cNão há jogadores vivos.");
        else
            page(users, 0, (user, slot) -> {

                Account account = user.getAccount();

                Player player = user.getPlayer();

                add(slot, Item.of(Material.SKULL_ITEM, 3, account.getColoredName(),
                                "",
                                "§7Vida: §c" + Util.formatDoubleWithoutRounding(player.getHealth()) + "❤",
                                "",
                                "§eClique para ir até o jogador.")
                        .skullByBase64(account.getSkin().getValue())
                        .click(event -> {
                            close();
                            sound(MenuSound.DONE);

                            getPlayer().teleport(player);
                        }));
            });

        show();
    }
}
