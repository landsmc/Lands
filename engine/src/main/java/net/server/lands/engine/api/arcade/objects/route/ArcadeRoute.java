package net.server.lands.engine.api.arcade.objects.route;

import lombok.Builder;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class ArcadeRoute {

    private final ArcadeType arcade;
    private final Slot slot;

    @Builder.Default
    private final PlayerState state = PlayerState.PLAYING;

    @Builder.Default
    private final List<UUID> companions = new ArrayList<>();

    @Builder.Default
    private final String arenaId = "";

    private final int mapId;
}
