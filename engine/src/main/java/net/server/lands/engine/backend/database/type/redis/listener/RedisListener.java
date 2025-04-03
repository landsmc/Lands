package net.server.lands.engine.backend.database.type.redis.listener;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.util.List;
import java.util.logging.Level;

@Getter
public class RedisListener {

    private final RedisDatabase redis;
    private final JedisPubSub pubSub;

    private final List<String> channels;

    public RedisListener(JedisPubSub pubSub, List<String> channels) {
        this.redis = Engine.getRedis();

        this.pubSub = pubSub;

        this.channels = channels;
    }

    public void load() {
        try (Jedis jedis = redis.getPool().getResource()) {
            try {
                jedis.subscribe(pubSub, channels.toArray(new String[0]));
            } catch (Exception e) {
                Engine.getLogger().log(Level.SEVERE, "Não foi possível registar os canais do Redis...", e);

                try {
                    pubSub.unsubscribe();
                } catch (Exception ignored) {
                }

                load();
            }
        }
    }
}