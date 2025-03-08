package net.server.lands.hub.menu.navigation.arcade.edit;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.hub.user.User;
import org.bukkit.entity.Player;

public class EditMenu extends Menu {

    private final ArcadeType arcade;
    private final User user;

    public EditMenu(Player player, ArcadeType arcade, Menu last) {
        super(player, "Editar inventário: " + arcade.getName(), last, 6);

        this.arcade = arcade;
        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        show();
    }
}
