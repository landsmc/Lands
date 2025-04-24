package net.server.lands.arcade.game.list.normal;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

public class Solo extends Arcade {

    public Solo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_SOLO, mapSource, minRooms, maxRooms);
    }
}
