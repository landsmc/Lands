package net.server.lands.arcade.game.list.boxing;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

public class Boxing extends Arcade {

    public Boxing(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_BOXING_1V1, mapSource, minRooms, maxRooms);
    }

}
