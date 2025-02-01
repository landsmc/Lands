package net.server.lands.engine.api.skin.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SkinCategory {

    OWN("Própria"),
    CUSTOM("Variada"),
    LIBRARY("Biblioteca");

    private final String name;
}
