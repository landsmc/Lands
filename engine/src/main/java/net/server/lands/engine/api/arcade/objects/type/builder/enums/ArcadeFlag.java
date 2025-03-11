package net.server.lands.engine.api.arcade.objects.type.builder.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ArcadeFlag {

    MENU_CUSTOM("Inventário customizado"),
    NON_NORMAL_STATS("Estatísticas não normais");

    private final String name;
}
