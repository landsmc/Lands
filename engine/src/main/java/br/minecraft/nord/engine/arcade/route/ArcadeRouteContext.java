package br.minecraft.nord.engine.arcade.route;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import br.minecraft.nord.engine.arcade.category.ArcadeCategory;
import br.minecraft.nord.engine.arcade.room.slot.Slot;
import br.minecraft.nord.engine.arcade.room.type.Type;
import br.minecraft.nord.engine.arcade.route.join.Join;
import br.minecraft.nord.engine.arcade.route.state.ArcadeState;
import br.minecraft.nord.engine.server.enums.ServerStyle;

import java.util.*;

@Getter
@Setter
@Builder
@ToString
public class ArcadeRouteContext {

    private final ArcadeCategory arcade;

    private final Slot slot;
    private final Type type;

    @Builder.Default
    private Join join = Join.PLAYER;

    @Builder.Default
    private ArcadeState state = ArcadeState.ALIVE;

    private final int roomId, mapId, maxPlayers;

    private int serverId;

    @Builder.Default
    private List<UUID> link = new ArrayList<>();

    private String arenaIdentifier, teamId;

    public boolean hasMap() {
        return mapId > 0;
    }

    public boolean isValid() {
        return arcade != null && arcade.getServer().isStyle(ServerStyle.ARCADE_GAMES);
    }

    public boolean isLinked() {
        return !link.isEmpty();
    }

    public boolean isSlot(Slot slot) {
        return this.slot.equals(slot);
    }
}
