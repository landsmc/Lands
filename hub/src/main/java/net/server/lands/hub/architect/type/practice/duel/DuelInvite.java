package net.server.lands.hub.architect.type.practice.duel;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.util.list.cache.CacheProvider;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
@RequiredArgsConstructor
public class DuelInvite {

    private static final CacheProvider<String, DuelInvite> cache = new CacheProvider<>(
            key -> null,
            Duration.ofSeconds(15),
            1000
    );

    private final UUID sender, receiver;

    private final ArcadeType arcade;

    private int mapId = -1;

    private long expiresAt;

    public static DuelInvite of(UUID sender, UUID receiver) {
        return cache.get(sender + ":" + receiver);
    }

    public static void remove(UUID sender, UUID receiver) {
        cache.getCache().invalidate(sender + ":" + receiver);
    }

    public void save() {
        this.expiresAt = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(15);

        cache.getCache().put(key(), this);
    }

    private String key() {
        return sender + ":" + receiver;
    }

    public boolean hasMap() {
        return mapId >= 0;
    }
}
