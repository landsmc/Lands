package net.server.lands.engine.bukkit.service.redis;

import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.bukkit.service.event.list.redis.RedisMessageEvent;
import redis.clients.jedis.JedisPubSub;

public class RedisMessenger extends JedisPubSub {

    @Override
    public void onMessage(String id, String message) {
        RedisChannel channel = RedisChannel.fromId(id);

        if (channel == null) return;

        new RedisMessageEvent(channel, id, message).call();
    }
}
