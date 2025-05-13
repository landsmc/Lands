package net.server.lands.engine.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

@Getter
@AllArgsConstructor
public enum ServerType {

    PROXY("Proxy", "proxy", ServerStyle.NORMAL, emptyList()),
    AUTH("Auth", "auth", ServerStyle.NORMAL, emptyList()),

    EVENT("Evento", "event", ServerStyle.NORMAL, emptyList()),

    HUB("Hub", "hub", ServerStyle.NORMAL, emptyList()),
    HUB_BEDWARS("BedWars", "hub-bedwars", ServerStyle.NORMAL, emptyList()),
    HUB_PVP("PvP", "hub-pvp", ServerStyle.NORMAL, emptyList()),
    HUB_PRACTICE("Practice", "hub-practice", ServerStyle.NORMAL, emptyList()),
    HUB_AQUATIC("Water Fight", "hub-aquatic", ServerStyle.NORMAL, emptyList()),

    /* Arcade Servers */
    PRACTICE("Practice", "practice", "DIAMOND_SWORD", ServerStyle.ARCADE_GAMES, singletonList(ServerFlag.NON_CHANGE_TAG), true),
    PVP("PvP", "pvp", "IRON_CHESTPLATE", ServerStyle.ARCADE_GAMES, emptyList(), true),
    BEDWARS("BedWars", "bedwars", "BED", ServerStyle.ARCADE_GAMES, singletonList(ServerFlag.MULTIPLE_SERVERS), true),
    AQUATIC("Water Fight", "aquatic", "WATER_BUCKET", ServerStyle.ARCADE_GAMES, singletonList(ServerFlag.NON_CHANGE_TAG), true),
    ;

    private final String name, id, icon;
    private final ServerStyle style;

    private final List<ServerFlag> flags;
    private final boolean shown;

    ServerType(String name, String id, ServerStyle style, List<ServerFlag> flags) {
        this(name, id, "", style, flags, false);
    }

    public static ServerType fromName(String name) {
        return list(type -> type.name().equalsIgnoreCase(name) || type.getName().equalsIgnoreCase(name))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public static List<ServerType> list() {
        return list(true);
    }

    public static List<ServerType> list(boolean withSimilar) {
        List<ServerType> list = Stream.of(values()).collect(Collectors.toList());

        if (!withSimilar) {
            Map<String, ServerType> uniqueServers = new HashMap<>();

            for (ServerType server : list) {
                uniqueServers.putIfAbsent(server.getName().toLowerCase(), server);
            }

            return new ArrayList<>(uniqueServers.values());
        }

        return list;
    }

    public static List<ServerType> list(Predicate<ServerType> filter) {
        return list().stream().filter(filter).collect(Collectors.toList());
    }

    public boolean isStyle(ServerStyle style) {
        return this.style.equals(style);
    }

    public boolean isArcade() {
        return isStyle(ServerStyle.ARCADE_GAMES);
    }

    public boolean hasFlag(ServerFlag flag) {
        return flags.contains(flag);
    }

    public boolean isLobby() {
        return name().startsWith("HUB_");
    }

    public boolean isSimilar(ServerType server) {
        return getName().equalsIgnoreCase(server.getName());
    }

    public ServerType getServerLobby() {
        if (isLobby() || this == EVENT) return HUB;

        return list(type -> type.isLobby() && type.getName().toLowerCase().endsWith(name.toLowerCase())).stream().findFirst().orElse(null);
    }

    public ServerType getRealServer() {
        if (isLobby()) {
            return list(server -> !server.isLobby() && server.getName().equalsIgnoreCase(getName()))
                    .stream()
                    .findFirst()
                    .orElse(null);
        }

        String[] split = name().split("_");

        String name = split.length > 1 ? split[1] : split[0];

        return list(type -> !type.isLobby() && (type.name().equalsIgnoreCase(name) || type.getName().equalsIgnoreCase(getName())))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public ArcadeType getArcade() {
        return ArcadeType.fromName(name());
    }
}
