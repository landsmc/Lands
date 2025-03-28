package net.server.lands.engine.backend.database.type.redis.message.list.profile.route;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;

import java.util.UUID;

@Getter
public class ProfileRouteArcadeSendMessage extends RedisMessage {

    private final UUID sender;

    private final ArcadeRoute route;

    public ProfileRouteArcadeSendMessage(UUID sender, ArcadeRoute route) {
        super(Constant.REDIS_CHANNEL_PROFILE_ARCADE_SEND_MESSAGE);

        this.sender = sender;
        this.route = route;
    }
}
