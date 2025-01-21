package net.minecraft.nord.pylon.bukkit.api.menu.item.objects;

import org.bukkit.inventory.InventoryView;

public interface ItemUpdater {
    void handle(InventoryView view);
}
