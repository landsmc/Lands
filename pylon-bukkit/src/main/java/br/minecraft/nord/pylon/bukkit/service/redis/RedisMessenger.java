package br.minecraft.nord.pylon.bukkit.service.redis;

import br.minecraft.nord.pylon.bukkit.event.list.redis.RedisMessageEvent;
import redis.clients.jedis.JedisPubSub;

public class RedisMessenger extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        new RedisMessageEvent(channel, message).call();
    }
}
