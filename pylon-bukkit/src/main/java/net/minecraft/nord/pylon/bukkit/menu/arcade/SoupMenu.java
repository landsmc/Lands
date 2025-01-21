package net.minecraft.nord.pylon.bukkit.menu.arcade;

import net.minecraft.nord.pylon.bukkit.api.menu.Menu;
import net.minecraft.nord.pylon.bukkit.api.menu.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class SoupMenu extends Menu {

    public SoupMenu(Player player) {
        super(player, "Sopas", true, 4);
    }

    @Override
    public void handle() {
        clear();

        for (int slot = 0; slot < (getRows() * 9); slot++)
            addItem(slot, ItemBuilder.of(Material.MUSHROOM_SOUP));

        display();
    }
}