package net.server.lands.engine.bukkit.api.npc.touch;

import org.bukkit.entity.Player;

public interface Touch {
    void handle(Player player, TouchType touchType);
}
