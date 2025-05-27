package br.lands.dev.engine.api.party.objects.reconnect;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.party.Party;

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
