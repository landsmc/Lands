package br.minecraft.nord.engine.bukkit.api.menu.item.objects;

import org.bukkit.event.player.PlayerInteractEvent;

public interface ItemInteract {
    void handle(PlayerInteractEvent event);
}
