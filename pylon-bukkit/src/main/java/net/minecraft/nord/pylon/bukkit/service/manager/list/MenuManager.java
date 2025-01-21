package net.minecraft.nord.pylon.bukkit.service.manager.list;

import net.minecraft.nord.pylon.bukkit.api.menu.Menu;
import net.minecraft.nord.pylon.controller.Controller;

import java.util.UUID;

public class MenuManager extends Controller<UUID, Menu> {

    @Override
    public void save(Menu menu) {
        getCache().put(menu.getPlayer().getUniqueId(), menu);
    }
}
