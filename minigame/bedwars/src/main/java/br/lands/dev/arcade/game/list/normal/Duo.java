package br.lands.dev.arcade.game.list.normal;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;

public class Duo extends Arcade {

    public Duo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_DUO, mapSource, minRooms, maxRooms);
    }
}
