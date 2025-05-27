package br.lands.dev.engine.api.item.objects;

import org.bukkit.event.inventory.InventoryClickEvent;

public interface ItemClick {
    void handle(InventoryClickEvent event);
}
