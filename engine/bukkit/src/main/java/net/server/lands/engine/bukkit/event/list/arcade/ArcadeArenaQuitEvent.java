package net.server.lands.engine.bukkit.event.list.arcade;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.bukkit.event.EventHandler;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public class ArcadeArenaQuitEvent extends EventHandler {

    private final Room arena;
    private final Player player;
}
