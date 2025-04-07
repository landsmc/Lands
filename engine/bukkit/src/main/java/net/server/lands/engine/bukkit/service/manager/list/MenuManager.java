package net.server.lands.engine.bukkit.service.manager.list;

import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.controller.Controller;

import java.util.UUID;

public class MenuManager extends Controller<UUID, Menu> {

    @Override
    public void save(Menu menu) {
        getCache().put(menu.getPlayer().getUniqueId(), menu);
    }
}
