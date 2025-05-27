package br.lands.dev.engine.backend.database.type.redis.message.list.arcade;

import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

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
