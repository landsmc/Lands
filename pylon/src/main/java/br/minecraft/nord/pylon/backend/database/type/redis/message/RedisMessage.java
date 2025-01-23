package br.minecraft.nord.pylon.backend.database.type.redis.message;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.pylon.Pylon;

@Getter
@AllArgsConstructor
public class RedisMessage {

    private final String channel;

    public void submit() {
        Pylon.getRedis().publish(channel, Pylon.getGson().toJson(this));
    }
}
