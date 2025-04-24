package net.server.lands.engine.api.arcade.objects.room.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RoomType {

    CUSTOM("Customizada"),
    CASUAL("Treino"),
    COMPETITIVE("Competitivo");

    private final String name;
}
