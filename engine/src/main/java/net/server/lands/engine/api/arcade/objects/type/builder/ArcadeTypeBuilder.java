package net.server.lands.engine.api.arcade.objects.type.builder;

import lombok.Builder;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.server.enums.ServerType;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class ArcadeTypeBuilder {

    private final String name;
    private final ServerType server;

    @Builder.Default
    private final List<String> lore = new ArrayList<>();

    @Builder.Default
    private final List<Slot> slots = new ArrayList<>();
}
