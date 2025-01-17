package net.minecraft.nord.pylon.proxy.service.redis;

import net.minecraft.nord.pylon.proxy.event.list.redis.RedisMessageEvent;
import redis.clients.jedis.JedisPubSub;

public class RedisMessenger extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        new RedisMessageEvent(channel, message).call();
    }
}
