package net.server.lands.engine.api.party.objects.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class PartyUser {

    private final UUID id;

    private final long joinedAt = System.currentTimeMillis();

    public Profile getProfile() {
        return Engine.getProfileData().of(id);
    }
}
