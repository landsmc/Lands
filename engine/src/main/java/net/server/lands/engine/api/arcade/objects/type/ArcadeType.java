package net.server.lands.engine.api.arcade.objects.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.assets.ArcadeAssets;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.builder.ArcadeTypeBuilder;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Material;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;

@Getter
@RequiredArgsConstructor
public enum ArcadeType {

    NONE(ArcadeTypeBuilder.builder().build()),

    /* Practice Modes */
    PRACTICE_SIMULATOR_1V1(ArcadeTypeBuilder.builder()
            .name("Simulator")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(singletonList(ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_SIMULATOR_1V1_DATA)
            .lore(asList(
                    "§7O Simulator é um modo de combate",
                    "§7entre 2 jogadores, onde ambos",
                    "§7podem usar kits."
            ))
            .build()),
    PRACTICE_SIMULATOR_2V2(ArcadeTypeBuilder.builder()
            .name("Simulator")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .flags(singletonList(ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_SIMULATOR_2V2_DATA)
            .lore(asList(
                    "§7O Simulator é um modo de combate",
                    "§7entre 2 jogadores, onde ambos",
                    "§7podem usar kits."
            ))
            .build()),
    ;

    private final ArcadeTypeBuilder builder;

    private static final Map<String, ArcadeType> arcadeCache = new HashMap<>();

    private static final Map<String, List<Slot>> slotCache;

    static {
        for (ArcadeType arcade : values()) {
            arcadeCache.put(arcade.name().toLowerCase(), arcade);
        }

        slotCache = arcadeCache.values().stream()
                .collect(Collectors.groupingBy(ArcadeType::name, Collectors.mapping(ArcadeType::getSlot, Collectors.toList())));
    }

    public static List<ArcadeType> list(Predicate<ArcadeType> condition) {
        return arcadeCache.values().stream().filter(condition).collect(Collectors.toList());
    }

    public static ArcadeType fromName(String name) {
        return arcadeCache.computeIfAbsent(name.toLowerCase(),
                key -> arcadeCache.values().stream().filter(arcade -> arcade.getName().equalsIgnoreCase(name)).findFirst().orElse(null));
    }

    public static List<ArcadeType> fromServer(ServerType server) {
        return list(arcade -> arcade.getServer() == server);
    }

    public String id() {
        return getServer().getName().toLowerCase() + "-" + getName().toLowerCase() + "-" + getSlot().name().toLowerCase();
    }

    /* Métodos do Builder */
    public String getName() {
        return builder.getName();
    }

    public String getFullName() {
        return getName() + " " + getSlot().getTag();
    }

    public ServerType getServer() {
        return builder.getServer();
    }

    public String getIconId() {
        return builder.getIconId();
    }

    public Material getIcon() {
        return Optional.ofNullable(Material.matchMaterial(getIconId())).orElse(Material.WEB);
    }

    public String getBase64() {
        return builder.getBase64();
    }

    public Slot getSlot() {
        return builder.getSlot();
    }

    public List<Slot> getSlots() {
        return slotCache.getOrDefault(name(), Collections.emptyList());
    }

    public List<String> getLore() {
        return builder.getLore();
    }

    public List<ArcadeFlag> getFlags() {
        return builder.getFlags();
    }

    public boolean hasFlag(ArcadeFlag flag) {
        return getFlags().contains(flag);
    }

    public int getPlayingNow() {
        return Engine.getArcadeData().getCurrentPlayers(this);
    }
}
