package net.server.lands.engine.backend.data.list.api;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class PartyData {

    private static final String PARTY_KEY = "party:";

    private final RedisDatabase redis;

    public void save(Party party) {
        redis.save(PARTY_KEY + party.getId(), party);
    }

    public void remove(String id) {
        redis.delete(PARTY_KEY + id);
    }

    public void update(Party party) {
        redis.update(PARTY_KEY + party.getId(), party);
    }

    public Party of(String id) {
        return redis.load(PARTY_KEY + id, Party.class);
    }

    public Party of(UUID chief) {
        return list().stream()
                .filter(party -> party.isChief(chief))
                .findFirst()
                .orElse(null);
    }

    public void clear() {
        list().forEach(Party::disband);
    }

    public List<Party> list() {
        return redis.loadAll(PARTY_KEY, Party.class);
    }
}
