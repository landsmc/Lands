package br.minecraft.nord.engine.api.skin.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SkinGender {

    MALE("Masculino"),
    FEMALE("Feminino"),
    UNISSEX("Unissex");

    private final String name;
}
