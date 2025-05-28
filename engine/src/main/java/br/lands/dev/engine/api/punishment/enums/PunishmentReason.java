package br.lands.dev.engine.api.punishment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

import static java.util.Collections.singletonList;

@Getter
@AllArgsConstructor
public enum PunishmentReason {

    NONE("Não informado"),
    BLACKLIST("Blacklist"),
    COMMUNITY("Diretrizes da Comunidade"),

    /* Ban Reasons */
    CHEATING("Uso de Trapaças", singletonList(PunishmentCategory.BAN)),

    /* Mute Reasons */
    REPORT("Uso inadequado de denúncias", singletonList(PunishmentCategory.MUTE));

    private final String name;
    private final List<PunishmentCategory> categories;

    PunishmentReason(String name) {
        this(name, Arrays.asList(PunishmentCategory.values()));
    }

    public static PunishmentReason from(String name) {
        return Arrays.stream(values())
                .filter(reason -> reason.name().equalsIgnoreCase(name) || reason.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean hasCategory(PunishmentCategory category) {
        return categories.contains(category);
    }
}
