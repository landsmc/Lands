package br.lands.dev.engine.backend.database.type.redis.message.list.server;

import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import lombok.Getter;

import java.util.UUID;

@Getter
public class ServerSendRequesterMessage extends RedisMessage {

    private final UUID requester;
    private final String serverName;

    public ServerSendRequesterMessage(UUID requester, String serverName) {
        super(RedisChannel.SERVER_SEND_REQUESTER);

        this.requester = requester;
        this.serverName = serverName;
    }
}
