package br.minecraft.nord.engine.proxy.service.redis;

import br.minecraft.nord.engine.proxy.event.list.redis.RedisMessageEvent;
import redis.clients.jedis.JedisPubSub;

public class RedisMessenger extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        new RedisMessageEvent(channel, message).call();
    }
}
