package br.minecraft.nord.engine.bukkit.service.manager.list;

import br.minecraft.nord.engine.bukkit.api.sidebar.Sidebar;
import br.minecraft.nord.engine.controller.Controller;

import java.util.UUID;

public class SidebarManager extends Controller<UUID, Sidebar> {

    @Override
    public void save(Sidebar sidebar) {
        getCache().put(sidebar.getOwner().getUniqueId(), sidebar);
    }
}
