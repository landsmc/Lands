package net.server.lands.engine.backend.database.type.redis;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.DatabaseCredentials;
import net.server.lands.engine.backend.database.DatabaseService;
import net.server.lands.engine.util.list.JsonUtil;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Getter
@RequiredArgsConstructor
public class RedisDatabase implements DatabaseService {

    private final DatabaseCredentials credential;

    private JedisPool pool;

    public RedisDatabase(boolean local) {
        this(local
                // Local
                ? DatabaseCredentials.builder()
                .host("127.0.0.1")
                .port(6379)
                .build()
                // Server
                : DatabaseCredentials.builder()
                .host("166.0.189.26")
                .port(6381)
                .password("iyYgAd6TN}trgGO3")
                .build());
    }

    @Override
    public void handle() {
        Instant now = Instant.now();

        Engine.getLogger().info("Iniciando conexão com o Redis...");

        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            try {
                JedisPoolConfig config = getJedisPoolConfig();

                if (credential.getPassword() != null && !credential.getPassword().isEmpty())
                    pool = new JedisPool(config, credential.getHost(), credential.getPort(), 0, credential.getPassword());
                else
                    pool = new JedisPool(config, credential.getHost(), credential.getPort(), 0);

                // Habilitando notificação de itens expirados
                try (Jedis jedis = pool.getResource()) {
                    jedis.configSet("notify-keyspace-events", "Ex");
                }

                break;
            } catch (Exception e) {
                Engine.getLogger().warning("Erro ao estabelecer conexão com o Redis. Tentativa " + (i + 1) + " de " + maxRetries);

                try {
                    Thread.sleep(1000); // Aguarda 1 segundo antes de tentar novamente
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        if (pool == null)
            Engine.getLogger().severe("Não foi possível efetuar a conexão com o Redis após " + maxRetries + " tentativas. Verifique as credenciais.");
        else
            Engine.getLogger().info("Conexão com Redis efetuada com sucesso. (Tempo médio: " + Duration.between(now, Instant.now()).toMillis() + "ms)");
    }

    private static JedisPoolConfig getJedisPoolConfig() {
        JedisPoolConfig config = new JedisPoolConfig();

        config.setMaxTotal(128);
        config.setMaxIdle(64);
        config.setMinIdle(8);
        config.setBlockWhenExhausted(true);
        config.setMaxWait(Duration.ofMillis(5000));
        config.setTestOnBorrow(true);
        config.setTestOnReturn(true);
        config.setTestWhileIdle(true);
        config.setMinEvictableIdleTime(Duration.ofSeconds(60));
        config.setTimeBetweenEvictionRuns(Duration.ofSeconds(30));
        config.setNumTestsPerEvictionRun(3);

        return config;
    }

    @Override
    public void disconnect() {
        if (isConnected()) {
            pool.destroy();
        }
    }

    @Override
    public boolean isConnected() {
        return pool != null && !pool.isClosed();
    }

    public boolean exists(String key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.exists(key);
        }
    }

    public void save(String key, Object object) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(key)) return;

            Map<String, String> fields = JsonUtil.objectToMap(object);

            fields.values().removeIf(Objects::isNull);

            jedis.hmset(key, fields);
        }
    }

    public void saveDefault(String key, Object value) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(key)) return;

            jedis.set(key, value.toString());
        }
    }

    public void saveDefault(String key, Object value, int expires) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(key)) return;

            jedis.setex(key, expires, value.toString());
        }
    }

    public Object getDefault(String key) {
        try (Jedis jedis = pool.getResource()) {
            if (!jedis.exists(key)) return null;

            return jedis.get(key);
        }
    }

    public void update(String key, Object object) {
        try (Jedis jedis = pool.getResource()) {
            if (!jedis.exists(key)) return;

            Map<String, String> fields = JsonUtil.objectToMap(object);

            fields.values().removeIf(Objects::isNull);

            jedis.hmset(key, fields);
        }
    }

    public void update(String key, Object object, int expireSeconds) {
        try (Jedis jedis = pool.getResource()) {
            if (!jedis.exists(key)) return;

            Map<String, String> fields = JsonUtil.objectToMap(object);

            fields.values().removeIf(Objects::isNull);

            jedis.hmset(key, fields);
            jedis.expire(key, expireSeconds);
        }
    }

    public void flush() {
        try (Jedis jedis = pool.getResource()) {
            jedis.flushAll();
        }
    }

    public void publish(String channel, String message) {
        try (Jedis jedis = pool.getResource()) {
            jedis.publish(channel, message);
        }
    }

    public void save(String key, Object object, int expire) {
        save(key, object);
        cache(key, expire);
    }

    public void delete(String key) {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(key);
        }
    }

    public void cache(String key, int seconds) {
        try (Jedis jedis = pool.getResource()) {
            jedis.expire(key, seconds);
        }
    }

    public void persist(String key) {
        try (Jedis jedis = pool.getResource()) {
            jedis.persist(key);
        }
    }

    public int ttl(String key) {
        try (Jedis jedis = pool.getResource()) {
            return (int) jedis.ttl(key);
        }
    }

    public void delete(String key, String... fields) {
        try (Jedis jedis = pool.getResource()) {
            jedis.hdel(key, fields);
        }
    }

    public <T> T load(String key, Class<T> tClass) {
        if (!exists(key)) return null;

        T t;

        try (Jedis jedis = pool.getResource()) {
            Map<String, String> fields = jedis.hgetAll(key);

            if (fields == null || fields.isEmpty()) return null;

            fields.values().removeIf(Objects::isNull);

            t = JsonUtil.mapToObject(fields, tClass);
        }

        return t;
    }

    public <T> List<T> loadAll(String key, Class<T> type) {
        List<T> list = new ArrayList<>();

        try (Jedis jedis = pool.getResource()) {
            Set<String> keys = jedis.keys(key + "*");

            if (keys == null || keys.isEmpty()) return list;

            for (String keyName : keys) {
                Map<String, String> fields = jedis.hgetAll(keyName);

                if (fields == null || fields.isEmpty()) continue;

                fields.values().removeIf(Objects::isNull);

                T object = JsonUtil.mapToObject(fields, type);

                if (object != null)
                    list.add(type.cast(object));
            }
        }

        return list;
    }

    public void removeAll(String key) {
        try (Jedis jedis = pool.getResource()) {
            Set<String> keys = jedis.keys(key + "*");

            if (keys.isEmpty()) return;

            keys.forEach(jedis::del);
        }
    }

    public int getNumberKeys(String key) {
        int count;

        try (Jedis jedis = pool.getResource()) {
            Set<String> members = jedis.smembers(key);

            count = members.size();

            return count;
        }
    }
}