package br.lands.dev.engine.api.party.objects.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class PartyUser {

    private final UUID id;

    private final long joinedAt = System.currentTimeMillis();

    public Account getProfile() {
        return Engine.getProfileData().of(id);
    }
}
