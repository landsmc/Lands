package net.minecraft.nord.pylon.arcade.category.builder;

import lombok.Builder;
import lombok.Getter;
import net.minecraft.nord.pylon.arcade.feature.ArcadeFeature;
import net.minecraft.nord.pylon.arcade.room.slot.Slot;
import net.minecraft.nord.pylon.arcade.room.type.Type;
import net.minecraft.nord.pylon.arcade.rule.ArcadeRule;
import net.minecraft.nord.pylon.arcade.style.ArcadeStyle;
import net.minecraft.nord.pylon.server.enums.ServerType;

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
