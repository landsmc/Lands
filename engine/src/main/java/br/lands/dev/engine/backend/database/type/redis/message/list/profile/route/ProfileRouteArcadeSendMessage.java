package br.lands.dev.engine.backend.database.type.redis.message.list.profile.route;

import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ProfileRouteArcadeSendMessage extends RedisMessage {

    private final UUID sender;

    private final ArcadeRoute route;

    public ProfileRouteArcadeSendMessage(UUID sender, ArcadeRoute route) {
        super(RedisChannel.PROFILE_ARCADE_SEND);

        this.sender = sender;
        this.route = route;
    }
}
