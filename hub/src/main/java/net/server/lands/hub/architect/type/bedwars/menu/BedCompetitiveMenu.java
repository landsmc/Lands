package net.server.lands.hub.architect.type.bedwars.menu;

import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class BedCompetitiveMenu extends Menu {

    private final User user;

    public BedCompetitiveMenu(Player player) {
        super(player, "Jogar competitivo", 3);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        int i = 10;
        for (Slot slot : Slot.values()) {

            add(i, Item.of(Material.BED, "§aCompetitivo (" + slot.getName() + ")",
                    ""));
            i++;
        }
        show();
    }
}
