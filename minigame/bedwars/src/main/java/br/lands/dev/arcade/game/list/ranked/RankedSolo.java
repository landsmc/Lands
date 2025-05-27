package br.lands.dev.arcade.game.list.ranked;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;

public class RankedSolo extends Arcade {

    public RankedSolo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_RANKED_SOLO, mapSource, minRooms, maxRooms);
    }

}
