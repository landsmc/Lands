package net.minecraft.nord.pylon.bukkit.service.manager.list;

import net.minecraft.nord.pylon.bukkit.api.sidebar.Sidebar;
import net.minecraft.nord.pylon.controller.Controller;

import java.util.UUID;

public class SidebarManager extends Controller<UUID, Sidebar> {

    @Override
    public void save(Sidebar sidebar) {
        getCache().put(sidebar.getOwner().getUniqueId(), sidebar);
    }
}
