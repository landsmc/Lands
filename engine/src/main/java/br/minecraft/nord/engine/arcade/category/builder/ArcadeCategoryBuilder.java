package br.minecraft.nord.engine.arcade.category.builder;

import lombok.Builder;
import lombok.Getter;
import br.minecraft.nord.engine.arcade.feature.ArcadeFeature;
import br.minecraft.nord.engine.arcade.room.slot.Slot;
import br.minecraft.nord.engine.arcade.room.type.Type;
import br.minecraft.nord.engine.arcade.rule.ArcadeRule;
import br.minecraft.nord.engine.arcade.style.ArcadeStyle;
import br.minecraft.nord.engine.server.enums.ServerType;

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
