package br.lands.dev.engine.bukkit.service.manager.list;

import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.controller.Controller;

import java.util.UUID;

public class MenuManager extends Controller<UUID, Menu> {

    @Override
    public void save(Menu menu) {
        getCache().put(menu.getPlayer().getUniqueId(), menu);
    }
}
