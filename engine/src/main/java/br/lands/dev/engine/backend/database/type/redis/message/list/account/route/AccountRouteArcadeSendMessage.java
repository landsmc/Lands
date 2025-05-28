package br.lands.dev.engine.backend.database.type.redis.message.list.account.route;

import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class AccountRouteArcadeSendMessage extends RedisMessage {

    private final UUID sender;

    private final ArcadeRoute route;

    public AccountRouteArcadeSendMessage(UUID sender, ArcadeRoute route) {
        super(RedisChannel.ACCOUNT_ARCADE_SEND);

        this.sender = sender;
        this.route = route;
    }
}
