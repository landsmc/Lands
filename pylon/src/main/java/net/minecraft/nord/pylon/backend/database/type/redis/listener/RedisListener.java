package net.minecraft.nord.pylon.backend.database.type.redis.listener;

import lombok.Getter;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.backend.database.type.redis.RedisDatabase;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.util.logging.Level;

@Getter
public class RedisListener {

    private final RedisDatabase redis;
    private final JedisPubSub pubSub;

    private final String[] channels;

    public RedisListener(JedisPubSub pubSub, String... channels) {
        this.redis = Pylon.getRedis();

        this.pubSub = pubSub;

        this.channels = channels;
    }

    public void load() {
        try (Jedis jedis = redis.getPool().getResource()) {
            try {
                jedis.subscribe(pubSub, channels);
            } catch (Exception e) {
                Pylon.getLogger().log(Level.SEVERE, "Não foi possível registar os canais do Redis...", e);

                try {
                    pubSub.unsubscribe();
                } catch (Exception ignored) {
                }

                load();
            }
        }
    }
}