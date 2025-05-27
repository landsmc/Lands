package br.lands.dev.engine.api.item.objects;

import org.bukkit.event.player.PlayerInteractEvent;

public interface ItemInteract {
    void handle(PlayerInteractEvent event);
}
