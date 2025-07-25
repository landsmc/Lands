package br.lands.dev.arcade.game.list.solo;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.event.IgnoreEvent;

@IgnoreEvent
public class Solo extends Arcade {

    public Solo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.AQUATIC_SOLO, mapSource, minRooms, maxRooms);
        setArcadeMinPlayers(4);
        setArcadeMaxPlayers(8);
    }
}
