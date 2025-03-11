package net.server.lands.engine.api.level.symbol;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LevelSymbol {

    ONE("✫"),
    TWO("✸"),
    THREE("ᨖ");

    private final String symbol;
}