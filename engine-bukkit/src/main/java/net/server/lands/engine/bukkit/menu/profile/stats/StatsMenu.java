package net.server.lands.engine.bukkit.menu.profile.stats;

import net.server.lands.engine.bukkit.api.menu.Menu;
import org.bukkit.entity.Player;

public class StatsMenu extends Menu {

    public StatsMenu(Player player, Menu last) {
        super(player, "Estatísticas", last, 4);
    }

    @Override
    public void build() {
        clear();

        show();
    }
}
