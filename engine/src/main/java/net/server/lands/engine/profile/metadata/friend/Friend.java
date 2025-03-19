package net.server.lands.engine.profile.metadata.friend;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;

import java.time.Instant;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Friend {

    private final UUID id;

    private final Instant createdAt = Instant.now();

    public String getName() {
        Profile profile = Engine.getProfileData().of(id);

        return profile != null ? profile.getName() : "...";
    }
}
