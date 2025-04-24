package net.server.lands.arcade.game.list.versus;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

public class TrioVersus extends Arcade {

    public TrioVersus(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_VERSUS_TRIO, mapSource, minRooms, maxRooms);
    }
}
