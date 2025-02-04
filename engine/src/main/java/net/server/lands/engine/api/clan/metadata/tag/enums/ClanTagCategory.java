package net.server.lands.engine.api.clan.metadata.tag.enums;

import java.util.Arrays;

public enum ClanTagCategory {
    PLAYER, CLAN, ALL;

    public static ClanTagCategory fromName(String name) {
        return Arrays.stream(values())
                .filter(tag -> tag.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
