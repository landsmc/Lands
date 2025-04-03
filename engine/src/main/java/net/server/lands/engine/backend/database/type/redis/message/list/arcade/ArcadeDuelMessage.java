package net.server.lands.engine.backend.database.type.redis.message.list.arcade;

import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ArcadeDuelMessage extends RedisMessage {

    private final UUID sender, receiver;

    private final ArcadeRoute route;

    public ArcadeDuelMessage(UUID sender, UUID receiver, ArcadeRoute route) {
        super(RedisChannel.ARCADE_DUEL);

        this.sender = sender;
        this.receiver = receiver;

        this.route = route;
    }
}
