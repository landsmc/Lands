package net.server.lands.engine.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.arcade.category.ArcadeCategory;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Collections.emptyList;

@Getter
@AllArgsConstructor
public enum ServerType {

    PROXY("Proxy", "proxy", ServerStyle.NORMAL, emptyList()),
    AUTH("Auth", "auth", ServerStyle.NORMAL, emptyList()),

    HUB("Hub", "hub", ServerStyle.NORMAL, emptyList()),
    HUB_BEDWARS("BedWars", "hub-bedwars", ServerStyle.NORMAL, emptyList()),
    HUB_PVP("PvP", "hub-pvp", ServerStyle.NORMAL, emptyList()),
    HUB_PRACTICE("Practice", "hub-practice", ServerStyle.NORMAL, emptyList()),
    HUB_AQUATIC("Water Fight", "hub-aquatic", ServerStyle.NORMAL, emptyList()),

    /* Arcade Servers */
    PRACTICE("Practice", "practice", "DIAMOND_SWORD", ServerStyle.ARCADE_GAMES, emptyList()),
    PVP("PvP", "pvp", "IRON_CHESTPLATE", ServerStyle.ARCADE_GAMES, emptyList()),
    BEDWARS("BedWars", "bedwars", "BED", ServerStyle.ARCADE_GAMES, emptyList()),
    AQUATIC("Water Fight", "aquatic", "WATER_BUCKET", ServerStyle.ARCADE_GAMES, emptyList()),
    ;

    private final String name, id, icon;
    private final ServerStyle style;

    private final List<ServerFlag> flags;

    ServerType(String name, String id, ServerStyle style, List<ServerFlag> flags) {
        this(name, id, "", style, flags);
    }

    public static ServerType fromName(String name) {
        return list(type -> type.name().equalsIgnoreCase(name) || type.getName().equalsIgnoreCase(name))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public static List<ServerType> list() {
        return Stream.of(values()).collect(Collectors.toList());
    }

    public static List<ServerType> list(Predicate<ServerType> filter) {
        return list().stream().filter(filter).collect(Collectors.toList());
    }

    public boolean isStyle(ServerStyle style) {
        return this.style.equals(style);
    }

    public boolean hasFlag(ServerFlag flag) {
        return flags.contains(flag);
    }

    public boolean isLobby() {
        return name().startsWith("HUB_");
    }

    public ServerType getServerLobby() {
        return list(type -> type.isLobby() && type.name.endsWith(name)).stream().findFirst().orElse(null);
    }

    public ServerType getRealServerOfLobby() {
        if (!isLobby()) return null;

        String realName = name().split("_")[1];

        return list(type -> !type.isLobby() && (type.name().equalsIgnoreCase(realName) || type.getName().equalsIgnoreCase(name)))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public ArcadeCategory getArcade() {
        return ArcadeCategory.of(name());
    }
}
