package net.server.lands.arcade.game.arena;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;

public class Arena extends Room {

    public Arena(int id, ArcadeHandler arcade, Map map, Slot slot, RoomType type) {
        super(id, arcade, map, slot, type);
    }

    @Override
    public Arcade getArcade() {
        return (Arcade) super.getArcade();
    }


}
