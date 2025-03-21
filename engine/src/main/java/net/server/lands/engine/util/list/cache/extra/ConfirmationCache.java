package net.server.lands.engine.util.list.cache.extra;

import net.server.lands.engine.util.list.cache.CacheProvider;

import java.time.Duration;
import java.util.UUID;

public class ConfirmationCache {

    private static final CacheProvider<String, UUID> cache = new CacheProvider<>(
            code -> null,
            Duration.ofSeconds(3),
            100
    );

    public static void save(String code, UUID id) {
        cache.save(code + ":" + id.toString(), id);
    }

    public static boolean has(String code, UUID id) {
        return cache.get(code + ":" + id.toString()) != null;
    }

    public static void remove(String code, UUID id) {
        cache.getCache().invalidate(code + ":" + id.toString());
    }
}
