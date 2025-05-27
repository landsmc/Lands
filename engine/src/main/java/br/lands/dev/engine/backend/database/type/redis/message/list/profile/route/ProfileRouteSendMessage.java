package br.lands.dev.engine.backend.database.type.redis.message.list.profile.route;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.metadata.route.Route;

import java.util.UUID;

@Getter
public class ProfileRouteSendMessage extends RedisMessage {

    private final UUID sender;

    private final Route route;

    public ProfileRouteSendMessage(Account account, Route route) {
        super(RedisChannel.PROFILE_ROUTE_SEND);

        this.sender = account.getId();
        this.route = route;
    }
}
