package br.com.nord.engine.bukkit.service.manager.list;

import br.com.nord.engine.bukkit.api.menu.Menu;
import br.com.nord.engine.controller.Controller;

import java.util.UUID;

public class MenuManager extends Controller<UUID, Menu> {

    @Override
    public void save(Menu menu) {
        getCache().put(menu.getPlayer().getUniqueId(), menu);
    }
}
