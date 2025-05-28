package br.lands.dev.engine.backend.database.type.redis.message.list.account.teleport;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class AccountTeleportRequestMessage extends RedisMessage {

    private final UUID sender, receiver;

    public AccountTeleportRequestMessage(UUID sender, UUID receiver) {
        super(RedisChannel.ACCOUNT_TELEPORT_REQUEST);

        this.sender = sender;
        this.receiver = receiver;
    }
}
