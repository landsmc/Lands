package net.server.lands.arcade.game.list.ranked;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

public class RankedDuo extends Arcade {

    public RankedDuo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_RANKED_DUO, mapSource, minRooms, maxRooms);
    }
}
