package br.minecraft.nord.pylon.bukkit.service.manager.list;

import br.minecraft.nord.pylon.bukkit.api.menu.Menu;
import br.minecraft.nord.pylon.controller.Controller;

import java.util.UUID;

public class MenuManager extends Controller<UUID, Menu> {

    @Override
    public void save(Menu menu) {
        getCache().put(menu.getPlayer().getUniqueId(), menu);
    }
}
