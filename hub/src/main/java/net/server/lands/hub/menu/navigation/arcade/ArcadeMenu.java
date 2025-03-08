package net.server.lands.hub.menu.navigation.arcade;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.hub.menu.navigation.arcade.edit.EditMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ArcadeMenu extends Menu {

    private final ArcadeType arcade;
    private final User user;

    public ArcadeMenu(Player player, ArcadeType arcade, Menu last) {
        super(player, "Jogar " + arcade.getName(), last, 3);

        this.arcade = arcade;
        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        if (arcade.hasFlag(ArcadeFlag.MENU_CUSTOM))
            add(2, 7, Item.of(Material.ANVIL, "§aEditar inventário",
                            "§7Customize os itens que",
                            "§7aparecerão no seu inventário.",
                            "",
                            "§eClique para editar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new EditMenu(getPlayer(), arcade, this).build();
                    }));

        show();
    }
}
