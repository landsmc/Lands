package net.server.lands.engine.backend.data.list.api;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.api.redirect.Redirect;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;

import java.util.UUID;

@RequiredArgsConstructor
public class RedirectData {

    private final RedisDatabase redis;

    private final String REDIRECT_KEY = "redirect:";

    public void save(Redirect redirect) {
        remove(redirect.getSender());

        redis.save(REDIRECT_KEY + redirect.getSender(), redirect, 5);
    }

    public void remove(UUID sender) {
        redis.delete(REDIRECT_KEY + sender);
    }

    public boolean has(UUID sender) {
        return redis.exists(REDIRECT_KEY + sender);
    }

    public UUID get(UUID sender) {
        return redis.load(REDIRECT_KEY + sender, Redirect.class).getReceiver();
    }

}
