package br.lands.dev.engine.backend.database.type.redis.message.list.account.friend;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class AccountFriendSeeMessage extends RedisMessage {

    private final UUID id;

    public AccountFriendSeeMessage(UUID id) {
        super(RedisChannel.ACCOUNT_FRIEND_SEE);

        this.id = id;
    }
}
