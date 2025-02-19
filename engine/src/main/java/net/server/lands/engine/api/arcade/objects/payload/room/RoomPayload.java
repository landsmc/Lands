package net.server.lands.engine.api.arcade.objects.payload.room;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;

@Getter
@Setter
public class RoomPayload {

    private final String id;
    private final Slot slot;

    private RoomState state;

    private int currentPlayers, minPlayers, maxPlayers;

    public RoomPayload(Room room) {
        this.id = room.id();

        this.slot = room.getSlot();
        this.state = room.getState();

        this.currentPlayers = room.getPlayers().size();

        this.minPlayers = room.getMinPlayers();
        this.maxPlayers = room.getMaxPlayers();
    }

    public RoomPayload update(Room room) {
        this.state = room.getState();

        this.currentPlayers = room.getPlayers().size();

        this.minPlayers = room.getMinPlayers();
        this.maxPlayers = room.getMaxPlayers();

        return this;
    }
}
