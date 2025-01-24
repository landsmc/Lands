package br.minecraft.nord.engine.backend.database.type.redis.message;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.engine.Engine;

@Getter
@AllArgsConstructor
public class RedisMessage {

    private final String channel;

    public void submit() {
        Engine.getRedis().publish(channel, Engine.getGson().toJson(this));
    }
}
