package br.lands.dev.engine.backend.database.type.redis.message.list.arcade;

import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ArcadeRouteSearchMessage extends RedisMessage {

    private final UUID sender;
    private final ArcadeRoute route;

    public ArcadeRouteSearchMessage(UUID sender, ArcadeRoute route) {
        super(RedisChannel.ARCADE_ROUTE_SEARCH);

        this.sender = sender;
        this.route = route;
    }
}
