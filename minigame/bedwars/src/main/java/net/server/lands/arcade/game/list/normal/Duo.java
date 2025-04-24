package net.server.lands.arcade.game.list.normal;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

public class Duo extends Arcade {

    public Duo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_DUO, mapSource, minRooms, maxRooms);
    }
}
