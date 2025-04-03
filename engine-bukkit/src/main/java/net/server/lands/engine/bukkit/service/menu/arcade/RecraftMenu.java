package net.server.lands.engine.bukkit.service.menu.arcade;

import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class RecraftMenu extends Menu {

    public RecraftMenu(Player player) {
        super(player, "Recraft's", true, 3);
    }

    @Override
    public void build() {
        clear();

        for (int slot = 0; slot < 9; slot++)
            add(slot, new Item(Material.RED_MUSHROOM, 64));

        for (int slot = 9; slot < 18; slot++)
            add(slot, new Item(Material.BROWN_MUSHROOM, 64));

        for (int slot = 18; slot < 27; slot++)
            add(slot, new Item(Material.BOWL, 64));

        show();
    }
}