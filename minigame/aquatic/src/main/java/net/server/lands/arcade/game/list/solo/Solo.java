package net.server.lands.arcade.game.list.solo;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.event.IgnoreEvent;

@IgnoreEvent
public class Solo extends Arcade {

    public Solo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.AQUATIC_SOLO, mapSource, minRooms, maxRooms);
    }
}
