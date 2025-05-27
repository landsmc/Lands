package br.lands.dev.engine.bukkit.event.list.player.objects;

import br.lands.dev.engine.bukkit.event.list.player.PlayerEvent;
import org.bukkit.entity.Player;

public class PlayerVanishEnterEvent extends PlayerEvent {
    public PlayerVanishEnterEvent(Player player) {
        super(player);
    }
}
