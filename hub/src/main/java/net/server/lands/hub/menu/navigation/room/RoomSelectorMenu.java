package net.server.lands.hub.menu.navigation.room;

import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.hub.user.User;
import org.bukkit.entity.Player;

public class RoomSelectorMenu extends Menu {

    private final User user;

    public RoomSelectorMenu(Player player) {
        super(player, "Selecionar sala", 3);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        show();
    }
}
