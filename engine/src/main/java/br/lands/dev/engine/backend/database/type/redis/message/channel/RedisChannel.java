package br.lands.dev.engine.backend.database.type.redis.message.channel;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@RequiredArgsConstructor
public enum RedisChannel {

    EXPIRATION("__keyevent@0__:expired"),

    // Sound Arrow
    ARROW_SOUND_GLOBAL,

    // Account Messages
    ACCOUNT_SEND_GLOBAL,
    ACCOUNT_FRIEND_SEE,
    ACCOUNT_TELEPORT_REQUEST,
    ACCOUNT_ARCADE_SEND,
    ACCOUNT_UPDATE_FIELD,
    ACCOUNT_ROUTE_SEND,
    ACCOUNT_GROUP_CHANGE,
    ACCOUNT_TAG_CHANGE,
    ACCOUNT_NICK_CHANGE,
    ACCOUNT_CLAN_MODIFY,
    ACCOUNT_CLAN_INFO,
    ACCOUNT_COMMAND_PROCESS,
    ACCOUNT_VIEW_PUNISHMENT,

    // Server
    SERVER_COMMAND,
    SERVER_SEND_REQUESTER,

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
