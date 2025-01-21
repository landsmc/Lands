package net.minecraft.nord.pylon.bukkit.api.menu.item.objects;

import org.bukkit.event.player.PlayerInteractEvent;

public interface ItemInteract {
    void handle(PlayerInteractEvent event);
}
