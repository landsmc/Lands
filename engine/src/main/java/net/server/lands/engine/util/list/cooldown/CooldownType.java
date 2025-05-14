package net.server.lands.engine.util.list.cooldown;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CooldownType {

    // Command cooldowns
    COMMAND_USE,
    TAG_CHANGE,
    SKIN_CHANGE,
    NICK_CHANGE,
    REPORT_SEND,
    PLAY_GAME,

    // Useful
    CHAT,
    TELEPORT_ALL;

    private final String id;

    CooldownType() {
        this.id = name().toLowerCase() + "_cooldown";
    }
}
