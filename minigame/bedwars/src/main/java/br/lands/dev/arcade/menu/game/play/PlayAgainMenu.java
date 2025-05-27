package br.lands.dev.arcade.menu.game.play;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

public class PlayAgainMenu extends Menu {

    private final User user;

    public PlayAgainMenu(Player player) {
        super(player, "Jogar novamente?", 3);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        Arena arena = user.getArena();

        add(11, Item.of(Material.EYE_OF_ENDER, "§aJogar novamente",
                        "§eClique para jogar novamente.")
                .click(event -> {
                    close();
                    sound(MenuSound.DONE);

                    getPlayer().performCommand("playagain");
                }));

        add(15, handleMapSelector(user.getAccount(), arena.getArcade().getType(), arena.getType()));

        addCloseButton();

        show();
    }

    protected Item handleMapSelector(Account account, ArcadeType arcade, RoomType type) {
        return Item.of(Material.MAP, "§aSelecionar mapa",
                        "§7Decida o mapa que você",
                        "§7deseja jogar.",
                        "",
                        "§7Exclusivo para §aVIPs",
                        "",
                        "§eClique para ver!")
                .flags(ItemFlag.values())
                .click(event -> {

                    if (!account.isVip()) {
                        sound(MenuSound.ERROR);
                        account.send("§cVocê não pode selecionar mapas.");
                        return;
                    }

                    sound(MenuSound.PAGINATED);
//                    new ArcadeMapMenu(getPlayer(), arcade, type, this).handle();
                });
    }
}
