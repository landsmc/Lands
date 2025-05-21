package net.server.lands.event.menu;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.Util;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import net.server.lands.event.user.User;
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

                Profile profile = user.getProfile();

                Player player = user.getPlayer();

                add(slot, Item.of(Material.SKULL_ITEM, 3, profile.getColoredName(),
                                "",
                                "§7Vida: §c" + Util.formatDoubleWithoutRounding(player.getHealth()) + "❤",
                                "",
                                "§eClique para ir até o jogador.")
                        .skullByBase64(profile.getSkin().getValue())
                        .click(event -> {
                            close();
                            sound(MenuSound.DONE);

                            getPlayer().teleport(player);
                        }));
            });

        show();
    }
}
