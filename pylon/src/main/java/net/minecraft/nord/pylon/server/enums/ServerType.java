package net.minecraft.nord.pylon.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static java.util.Collections.emptyList;

@Getter
@AllArgsConstructor
public enum ServerType {

    PROXY("Proxy", "proxy", ServerStyle.NORMAL, emptyList()),
    HUB("Hub", "hub", ServerStyle.NORMAL, emptyList()),;

    private final String name, id;
    private final ServerStyle style;

    private final List<ServerFlag> flags;

    public static ServerType fromName(String name) {
        return Arrays.stream(values())
                .filter(server -> server.name().equalsIgnoreCase(name) || server.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean isStyle(ServerStyle style) {
        return this.style.equals(style);
    }

    public boolean hasFlag(ServerFlag flag) {
        return flags.contains(flag);
    }
}
