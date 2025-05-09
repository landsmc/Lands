package net.server.lands.engine.bukkit.event.list.player;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.bukkit.event.EventHandler;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public class PlayerEvent extends EventHandler {
    private final Player player;
}
