package net.server.lands.engine.api.item.objects;

import org.bukkit.inventory.InventoryView;

public interface ItemUpdater {
    void handle(InventoryView view);
}
