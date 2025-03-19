package net.server.lands.engine.api.punishment.enums;

import java.util.Arrays;

public enum PunishmentCategory {
    BAN, MUTE, BLACKLIST;

    public static PunishmentCategory from(String name) {
        return Arrays.stream(values())
                .filter(category -> category.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
