package net.server.lands.engine.profile.metadata.block;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Block {

    private final UUID id;
    private final long createdAt = System.currentTimeMillis();

    public String getName() {
        Profile profile = Engine.getProfileData().of(id);

        return profile != null ? profile.getName() : "...";
    }
}
