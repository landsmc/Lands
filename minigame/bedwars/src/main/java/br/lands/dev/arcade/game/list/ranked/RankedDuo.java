package br.lands.dev.arcade.game.list.ranked;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;

public class RankedDuo extends Arcade {

    public RankedDuo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_RANKED_DUO, mapSource, minRooms, maxRooms);
    }
}
