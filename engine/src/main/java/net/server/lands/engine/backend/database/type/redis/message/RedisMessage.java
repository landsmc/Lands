package net.server.lands.engine.backend.database.type.redis.message;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
@AllArgsConstructor
public class RedisMessage {

    private final RedisChannel channel;

    public void submit() {
        Engine.getRedis().publish(channel.getId(), Engine.getGson().toJson(this));
    }
}
