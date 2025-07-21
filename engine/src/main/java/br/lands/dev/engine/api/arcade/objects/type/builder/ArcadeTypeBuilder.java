package br.lands.dev.engine.api.arcade.objects.type.builder;

import lombok.Builder;
import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.server.enums.ServerType;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class ArcadeTypeBuilder {

    @Builder.Default
    private final String name = "";
    @Builder.Default
    private final ServerType server = ServerType.PROXY;

    @Builder.Default
    private final String iconId = "WEB";

    @Builder.Default
    private final String base64 = "";

    @Builder.Default
    private final Slot slot = Slot.NONE;

    @Builder.Default
    private final boolean onlySlotName = false;

    @Builder.Default
    private final List<String> lore = new ArrayList<>();

    @Builder.Default
    private final List<RoomType> types = new ArrayList<>();

    @Builder.Default
    private final List<ArcadeFlag> flags = new ArrayList<>();
}
