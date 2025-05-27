package br.lands.dev.engine.proxy.service.event.list.redis;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.proxy.service.event.EventHandler;

@Getter
@AllArgsConstructor
public class RedisMessageEvent extends EventHandler {

    private final RedisChannel channel;
    private final String channelId, message;

    public JsonObject getJson() {
        return Engine.getParser().parse(message).getAsJsonObject();
    }

    public <T extends RedisMessage> T getRedisMessage(Class<T> messageClass) {
        return Engine.getGson().fromJson(getJson(), messageClass);
    }
}
