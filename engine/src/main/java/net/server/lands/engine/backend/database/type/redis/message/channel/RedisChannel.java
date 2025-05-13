package net.server.lands.engine.backend.database.type.redis.message.channel;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@RequiredArgsConstructor
public enum RedisChannel {

    EXPIRATION("__keyevent@0__:expired"),
    SERVER_COMMAND,

    // Sound Arrow
    ARROW_SOUND_GLOBAL,

    // Profile Messages
    PROFILE_SEND_GLOBAL,
    PROFILE_FRIEND_SEE,
    PROFILE_TELEPORT_REQUEST,
    PROFILE_ARCADE_SEND,
    PROFILE_UPDATE_FIELD,
    PROFILE_ROUTE_SEND,
    PROFILE_GROUP_CHANGE,
    PROFILE_TAG_CHANGE,
    PROFILE_NICK_CHANGE,
    PROFILE_CLAN_MODIFY,
    PROFILE_CLAN_INFO,
    PROFILE_COMMAND_PROCESS,

    // Arcade Messages
    ARCADE_DUEL,
    ARCADE_ROUTE_SEARCH,

    // Payment Messages
    PAYMENT_GENERATE,
    PAYMENT_GENERATED,
    PAYMENT_RECEIVED,
    PAYMENT_CANCELLED,

    // Event Messages
    EVENT_OPEN_MESSAGE,
    EVENT_CLOSED_MESSAGE;

    private final String id;

    RedisChannel() {
        this.id = name().toLowerCase();
    }

    public static RedisChannel fromId(String id) {
        return Arrays.stream(values()).filter(channel -> channel.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public static List<String> ids() {
        return Arrays.stream(values()).map(RedisChannel::getId).collect(Collectors.toList());
    }
}
