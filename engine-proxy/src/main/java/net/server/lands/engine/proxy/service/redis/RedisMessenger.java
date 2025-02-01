package net.server.lands.engine.proxy.service.redis;

import net.server.lands.engine.proxy.event.list.redis.RedisMessageEvent;
import redis.clients.jedis.JedisPubSub;

public class RedisMessenger extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        new RedisMessageEvent(channel, message).call();
    }
}
