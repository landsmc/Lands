package net.server.lands.engine.proxy.service.redis;

import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.proxy.service.event.list.redis.RedisMessageEvent;
import redis.clients.jedis.JedisPubSub;

public class RedisMessenger extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        new RedisMessageEvent(RedisChannel.fromId(channel), channel, message).call();
    }
}
