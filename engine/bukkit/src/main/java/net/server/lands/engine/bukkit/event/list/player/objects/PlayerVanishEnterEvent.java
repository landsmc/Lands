package net.server.lands.engine.bukkit.event.list.player.objects;

import net.server.lands.engine.bukkit.event.list.player.PlayerEvent;
import org.bukkit.entity.Player;

public class PlayerVanishEnterEvent extends PlayerEvent {
    public PlayerVanishEnterEvent(Player player) {
        super(player);
    }
}
