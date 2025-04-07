package net.server.lands.engine.bukkit.service.event.list.redis;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.bukkit.service.event.EventHandler;

@Getter
@AllArgsConstructor
public class RedisMessageEvent extends EventHandler {

    private final RedisChannel channel;

    private final String channelId, message;

    public JsonObject getJson() {
        return Engine.getParser().parse(message).getAsJsonObject();
    }

    public <T extends RedisMessage> T getRedisMessage(Class<T> messageClass) {
        return Engine.getGson().fromJson(message, messageClass);
    }
}
