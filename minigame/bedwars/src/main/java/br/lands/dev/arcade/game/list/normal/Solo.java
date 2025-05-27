package br.lands.dev.arcade.game.list.normal;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;

public class Solo extends Arcade {

    public Solo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_SOLO, mapSource, minRooms, maxRooms);
    }
}
