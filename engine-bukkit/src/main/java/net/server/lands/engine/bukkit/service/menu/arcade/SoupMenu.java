package net.server.lands.engine.bukkit.service.menu.arcade;

import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.api.item.Item;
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