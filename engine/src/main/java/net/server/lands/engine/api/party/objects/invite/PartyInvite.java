package net.server.lands.engine.api.party.objects.invite;

import lombok.Getter;
import net.server.lands.engine.util.list.cache.CacheProvider;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Getter
public class PartyInvite {

    private static final CacheProvider<String, PartyInvite> cache = new CacheProvider<>(
            key -> null,
            Duration.ofSeconds(90),
            1000
    );

    private final String id;
    private final UUID sender, receiver;

    public PartyInvite(String id, UUID sender, UUID receiver) {
        this.id = id;

        this.sender = sender;
        this.receiver = receiver;

        save();
    }

    private String cacheKey() {
        return id + ":" + receiver;
    }

    protected void save() {
        cache.getCache().put(cacheKey(), this);
    }

    public static List<PartyInvite> invites(String id) {
        return cache.getCache().asMap().entrySet()
                .stream()
                .filter(entry -> entry.getKey().startsWith(id + ":"))
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
    }

    public static PartyInvite get(String id, UUID receiver) {
        return cache.get(id + ":" + receiver);
    }

    public static boolean has(String id, UUID receiver) {
        return get(id, receiver) != null;
    }

    public static void remove(String id, UUID receiver) {
        cache.getCache().invalidate(id + ":" + receiver);
    }
}
