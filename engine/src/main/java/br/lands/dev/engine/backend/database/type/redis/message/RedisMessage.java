package br.lands.dev.engine.backend.database.type.redis.message;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
@AllArgsConstructor
public class RedisMessage {

    private final RedisChannel channel;

    public void submit() {
        Engine.getRedis().publish(channel.getId(), Engine.getGson().toJson(this));
    }
}
