package net.minecraft.nord.pylon.arcade.room.payload;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.arcade.room.Room;
import net.minecraft.nord.pylon.arcade.room.map.Map;
import net.minecraft.nord.pylon.arcade.room.phase.RoomPhase;
import net.minecraft.nord.pylon.arcade.room.type.Type;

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