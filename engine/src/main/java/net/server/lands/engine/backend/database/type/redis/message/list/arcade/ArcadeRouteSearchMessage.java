package net.server.lands.engine.backend.database.type.redis.message.list.arcade;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;

import java.util.UUID;

@Getter
public class ArcadeRouteSearchMessage extends RedisMessage {

    private final UUID sender;
    private final ArcadeRoute route;

    public ArcadeRouteSearchMessage(UUID sender, ArcadeRoute route) {
        super(Constant.REDIS_CHANNEL_ARCADE_ROUTE_SEARCH);

        this.sender = sender;
        this.route = route;
    }
}
