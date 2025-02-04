package net.server.lands.engine.util.list.cache;

import com.github.benmanes.caffeine.cache.CacheLoader;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import lombok.Getter;

import java.time.Duration;

@Getter
public class CacheCreator<K, V> {

    private final LoadingCache<K, V> cache;

    public CacheCreator(CacheLoader<K, V> loader, Duration duration, int maximumSize) {
        this.cache = Caffeine.newBuilder()
                .expireAfterAccess(duration)
                .maximumSize(maximumSize)
                .build(loader);
    }

}
