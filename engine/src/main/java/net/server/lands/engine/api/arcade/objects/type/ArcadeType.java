package net.server.lands.engine.api.arcade.objects.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.builder.ArcadeTypeBuilder;
import net.server.lands.engine.server.enums.ServerType;

import java.util.Arrays;
import java.util.List;

@Getter
@RequiredArgsConstructor
public enum ArcadeType {

    NONE(ArcadeTypeBuilder.builder().build());

    private final ArcadeTypeBuilder builder;

    public static ArcadeType fromName(String name) {
        return Arrays.stream(values())
                .filter(arcade -> arcade.name().equalsIgnoreCase(name) || arcade.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public String id() {
        return getServer().getName().toLowerCase() + "-" + getName().toLowerCase();
    }

    /* Métodos do Builder */
    public String getName() {
        return builder.getName();
    }

    public ServerType getServer() {
        return builder.getServer();
    }

    public List<String> getLore() {
        return builder.getLore();
    }

    public List<Slot> getSlots() {
        return builder.getSlots();
    }

    public int getPlayingNow() {
        return Engine.getArcadeData().getCurrentPlayers(this);
    }
}
