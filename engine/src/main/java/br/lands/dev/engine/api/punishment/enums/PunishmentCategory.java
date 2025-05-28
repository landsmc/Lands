package br.lands.dev.engine.api.punishment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
@AllArgsConstructor
public enum PunishmentCategory {

    BAN("Banimento"),
    MUTE("Mute"),
    BLACKLIST("Blacklist");

    private final String name;

    public static PunishmentCategory from(String name) {
        return Arrays.stream(values())
                .filter(category -> category.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static List<PunishmentCategory> list() {
        return List.of(values());
    }
}
