package net.server.lands.engine.util.list.cache;

import com.github.benmanes.caffeine.cache.CacheLoader;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import lombok.Getter;

import java.time.Duration;

@Getter
public class CacheCreator<K, V> {

    private final LoadingCache<K, V> cache;

    public CacheCreator(long expireAfterAccess, int maximumSize, CacheLoader<K, V> loader) {
        this.cache = Caffeine.newBuilder()
                .expireAfterAccess(Duration.ofSeconds(expireAfterAccess))
                .maximumSize(maximumSize)
                .build(loader);
    }

}
