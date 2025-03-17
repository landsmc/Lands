package net.server.lands.hub.menu.navigation.room;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class RoomSelectorMenu extends Menu {

    public RoomSelectorMenu(Player player) {
        super(player, "Selecionar sala", 3);
    }

    @Override
    public void build() {
        clear();

        add(2, 2, Item.of(Material.STAINED_GLASS_PANE, 14, "§eLobby #1",
                        "",
                "§cVocê está aqui.")
                .click(event -> sound(MenuSound.ERROR)));

        show();
    }
}
