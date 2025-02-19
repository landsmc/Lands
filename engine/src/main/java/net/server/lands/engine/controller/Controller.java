package net.server.lands.engine.controller;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
public abstract class Controller<K, V> {

    private final Map<K, V> cache = new ConcurrentHashMap<>();

    public abstract void save(V value);

    public V of(K key) {
        return cache.get(key);
    }

    public V of(Predicate<V> filter) {
        for (V value : cache.values()) {
            if (filter.test(value)) return value;
        }

        return null;
    }

    public void remove(K key) {
        cache.remove(key);
    }

    public boolean contains(K key) {
        return cache.containsKey(key);
    }

    public boolean contains(Predicate<V> predicate) {
        return cache.values().stream().anyMatch(predicate);
    }

    public List<V> list() {
        return new ArrayList<>(cache.values());
    }

    public List<V> list(Predicate<V> filter) {
        return cache.values().stream().filter(filter).collect(Collectors.toList());
    }

    public int size() {
        return cache.size();
    }
}
