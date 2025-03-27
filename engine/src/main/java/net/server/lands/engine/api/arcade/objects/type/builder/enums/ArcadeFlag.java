package net.server.lands.engine.api.arcade.objects.type.builder.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ArcadeFlag {

    MENU_CUSTOM("Inventário customizado"),
    NON_NORMAL_STATS("Estatísticas não normais"),
    WITHOUT_MOVING_STARTING("Sem se mover iniciando"),
    NOT_WITHDRAW("Não retirar vida"),
    DAMAGE("Dano"),
    ONLY_PLAYER_DAMAGE("Apenas dano de jogador"),
    NON_BLOCK_BREAK_NOTIFY("Não notificar quebrar bloco"),
    FALL_DAMAGE("Dano de queda"),
    LEVEL_BAR_XP("Barra de XP"),
    DROP_ALL("Dropar todos itens"),
    CAN_MOVE_ARMOR("Não pode mover armadura"),
    BUILD("Construções"),
    NON_TELEPORT_STARTING("Não teleportar quando inicia"),
    NOT_PULL_PARTY("Não puxar party"),
    CABIN("Cabines");

    private final String name;
}
