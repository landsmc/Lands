package net.server.lands.engine.arcade.route.join;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ArcadeJoin {

    PLAYER("Jogador"),
    VANISH("Vanish"),
    SPECTATOR("Espectador");

    private final String name;
}
