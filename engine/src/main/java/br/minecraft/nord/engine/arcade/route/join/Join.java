package br.minecraft.nord.engine.arcade.route.join;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Join {

    PLAYER("Jogador"),
    VANISH("Vanish"),
    SPECTATOR("Espectador");

    private final String name;
}
