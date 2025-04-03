package net.server.lands.engine.backend.database.type.redis.message.list.arcade;

import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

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
