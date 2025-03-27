package net.server.lands.engine.api.party.objects.reconnect;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.party.Party;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@RequiredArgsConstructor
public class PartyReconnect {

    private final UUID id;
    private final String partyId;

    private final long expiresAt = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(3);

    public boolean hasExpired() {
        return expiresAt <= System.currentTimeMillis();
    }

    public Party getParty() {
        return Engine.getPartyData().of(partyId);
    }
}
