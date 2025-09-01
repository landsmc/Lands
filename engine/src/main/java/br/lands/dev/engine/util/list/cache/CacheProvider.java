package br.lands.dev.engine.util.list.cache;

import com.github.benmanes.caffeine.cache.CacheLoader;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public class CacheProvider<K, V> {

    private final LoadingCache<K, V> cache;

    public CacheProvider(CacheLoader<K, V> loader, Duration duration, int maximumSize) {
        this(Caffeine.newBuilder()
                .expireAfterWrite(duration)
                .maximumSize(maximumSize)
                .build(loader));
    }

    public V get(K key) {
        return cache.get(key);
    }

    public void save(K key, V value) {
        cache.put(key, value);
    }

    public void remove(K key)
    {
        cache.invalidate(key);
    }

}
