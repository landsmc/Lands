package net.server.lands.engine.arcade.room.payload;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.arcade.room.Room;
import net.server.lands.engine.arcade.room.map.Map;
import net.server.lands.engine.arcade.room.phase.RoomPhase;
import net.server.lands.engine.arcade.room.type.Type;

@Getter
@Setter
public class RoomPayload {

    private final int id;
    private final String identifier;

    private final Map map;
    private final Type type;

    private RoomPhase phase;

    private int onlinePlayers;

    public RoomPayload(Room room) {
        this.id = room.getId();
        this.identifier = room.getIdentifier();

        this.map = room.getMap();
        this.type = room.getType();

        this.phase = room.getPhase();
    }
}