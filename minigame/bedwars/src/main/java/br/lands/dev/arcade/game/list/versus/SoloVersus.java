package br.lands.dev.arcade.game.list.versus;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;

public class SoloVersus extends Arcade {

    public SoloVersus(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_VERSUS_SOLO, mapSource, minRooms, maxRooms);
    }
}
