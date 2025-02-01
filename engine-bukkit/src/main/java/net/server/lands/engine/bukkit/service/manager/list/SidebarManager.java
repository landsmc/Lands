package net.server.lands.engine.bukkit.service.manager.list;

import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.controller.Controller;

import java.util.UUID;

public class SidebarManager extends Controller<UUID, Sidebar> {

    @Override
    public void save(Sidebar sidebar) {
        getCache().put(sidebar.getOwner().getUniqueId(), sidebar);
    }
}
