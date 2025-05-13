package net.server.lands.engine.bukkit.event.list.player.objects;

import net.server.lands.engine.bukkit.event.list.player.PlayerEvent;
import org.bukkit.entity.Player;

public class PlayerVanishQuitEvent extends PlayerEvent {
    public PlayerVanishQuitEvent(Player player) {
        super(player);
    }
}
