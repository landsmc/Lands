package net.server.lands.engine.api.arcade.objects.route;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class ArcadeRoute {

    @Builder.Default
    private final ArcadeType arcade = ArcadeType.NONE;
    @Builder.Default
    private final Slot slot = Slot.NONE;

    @Builder.Default
    private final PlayerState state = PlayerState.PLAYING;

    @Builder.Default
    private final RoomType type = RoomType.CASUAL;

    @Builder.Default
    private final List<UUID> companions = new ArrayList<>();

    @Builder.Default
    private final String arenaId = "";

    @Builder.Default
    private final int serverId = 0;

    @Builder.Default
    private final String teamId = "";

    @Builder.Default
    private final int maxPlayers = -1;

    @Builder.Default
    private int mapId = -1;

    @Override
    public boolean equals(Object routeObj) {
        if (this == routeObj) return true;
        if (routeObj.getClass() != this.getClass()) return false;

        ArcadeRoute route = (ArcadeRoute) routeObj;

        return route.getArcade() == arcade && route.getSlot() == slot && route.getArenaId().equalsIgnoreCase(arenaId);
    }

    public boolean isValid() {
        return arcade != ArcadeType.NONE;
    }

    public boolean hasMap() {
        return mapId >= 0;
    }

    public boolean isState(PlayerState state) {
        return this.state == state;
    }

    public boolean hasPreRequired() {
        return isValid() && hasMap();
    }

    @Override
    public String toString() {
        return Engine.getGson().toJson(this);
    }
}
