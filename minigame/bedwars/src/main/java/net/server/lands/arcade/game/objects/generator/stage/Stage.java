package net.server.lands.arcade.game.objects.generator.stage;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Stage {

    NONE("", ""),
    ONE("I", "+50% de recursos"),
    TWO("II", "+100% de recursos"),
    THREE("III", "Gera esmeraldas"),
    FOUR("IV", "+200% de recursos");

    private final String id, lore;

    public int getCost() {
        return ordinal() * 2;
    }
}
