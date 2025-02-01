package net.server.lands.engine.arcade.category.builder;

import lombok.Builder;
import lombok.Getter;
import net.server.lands.engine.arcade.feature.ArcadeFeature;
import net.server.lands.engine.arcade.room.slot.Slot;
import net.server.lands.engine.arcade.room.type.Type;
import net.server.lands.engine.arcade.rule.ArcadeRule;
import net.server.lands.engine.arcade.style.ArcadeStyle;
import net.server.lands.engine.server.enums.ServerType;

import java.util.Collections;
import java.util.List;

@Getter
@Builder
public class ArcadeCategoryBuilder {

    private final ServerType server;

    @Builder.Default
    private final ArcadeRule rule = ArcadeRule.NONE;
    @Builder.Default
    private final ArcadeStyle style = ArcadeStyle.NONE;

    private final String name;
    @Builder.Default
    private final String iconId = "AIR";

    @Builder.Default
    private final List<Slot> slots = Collections.singletonList(Slot.NONE);
    @Builder.Default
    private final List<String> lore = Collections.emptyList();

    @Builder.Default
    private final List<ArcadeFeature> features = Collections.emptyList();

    @Builder.Default
    private final List<Type> types = Collections.emptyList();
}
