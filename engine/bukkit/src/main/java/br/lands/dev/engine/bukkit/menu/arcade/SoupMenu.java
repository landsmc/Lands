package br.lands.dev.engine.bukkit.menu.arcade;

import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class SoupMenu extends Menu {

    public SoupMenu(Player player) {
        super(player, "Sopas", true, 4);
    }

    @Override
    public void build() {
        clear();

        for (int slot = 0; slot < (getRows() * 9); slot++)
            add(slot, Item.of(Material.MUSHROOM_SOUP));

        show();
    }
}