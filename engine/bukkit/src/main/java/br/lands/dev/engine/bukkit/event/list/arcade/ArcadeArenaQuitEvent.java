package br.lands.dev.engine.bukkit.event.list.arcade;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.bukkit.event.EventHandler;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public class ArcadeArenaQuitEvent extends EventHandler {

    private final Room arena;
    private final Player player;
}
