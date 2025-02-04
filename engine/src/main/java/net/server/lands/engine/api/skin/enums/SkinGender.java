package net.server.lands.engine.api.skin.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum SkinGender {

    MALE("Masculino"),
    FEMALE("Feminino"),
    UNISSEX("Unissex");

    private final String name;

    public static SkinGender fromName(String name) {
        return Arrays.stream(values())
                .filter(gender -> gender.name().equalsIgnoreCase(name) || gender.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
