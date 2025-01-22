package net.minecraft.nord.pylon.arcade.category;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.arcade.category.builder.ArcadeCategoryBuilder;
import net.minecraft.nord.pylon.arcade.feature.ArcadeFeature;
import net.minecraft.nord.pylon.arcade.room.slot.Slot;
import net.minecraft.nord.pylon.arcade.room.type.Type;
import net.minecraft.nord.pylon.arcade.rule.ArcadeRule;
import net.minecraft.nord.pylon.arcade.style.ArcadeStyle;
import net.minecraft.nord.pylon.server.enums.ServerType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Collections.singletonList;
import static java.util.Arrays.asList;

@Getter
@RequiredArgsConstructor
public enum ArcadeCategory {

    NONE(ArcadeCategoryBuilder.builder().server(ServerType.PROXY).name("Vázio").build());

    private final ArcadeCategoryBuilder builder;

    public static ArcadeCategory of(String name) {
        return Arrays.stream(values())
                .filter(category -> category.name().equalsIgnoreCase(name) || category.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static List<ArcadeCategory> list() {
        return Stream.of(values()).collect(Collectors.toList());
    }

    public static List<ArcadeCategory> list(Predicate<ArcadeCategory> filter) {
        return list().stream().filter(filter).collect(Collectors.toList());
    }

    public static List<ArcadeCategory> of(ServerType server) {
        return new ArrayList<>(list(arcade -> arcade.getServer().equals(server)));
    }

    public boolean isSingleSlot() {
        return getSlots().size() == 1;
    }

    public boolean hasSlot(Slot slot) {
        return getSlots().contains(slot);
    }

    public boolean hasFeature(ArcadeFeature feature) {
        return getFeatures().contains(feature);
    }

    public int getPlayingNow() {
        return Pylon.getArcadeData().getOnlinePlayers(this);
    }

    public String getId() {
        return getServer().name().toLowerCase() + ":" + name().toLowerCase();
    }

    public ServerType getServer() {
        return builder.getServer();
    }

    public ArcadeRule getRule() {
        return builder.getRule();
    }

    public ArcadeStyle getStyle() {
        return builder.getStyle();
    }

    public String getName() {
        return builder.getName();
    }

    public String getFullName() {
        return getServer().getName() + " " + getName();
    }

    public String getIconId() {
        return builder.getIconId();
    }

    public List<Slot> getSlots() {
        return builder.getSlots();
    }

    public List<String> getLore() {
        return builder.getLore();
    }

    public List<ArcadeFeature> getFeatures() {
        return builder.getFeatures();
    }

    public List<Type> getTypes() {
        return builder.getTypes();
    }

}
