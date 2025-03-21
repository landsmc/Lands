package net.server.lands.engine.profile.metadata.friend.info.request;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@RequiredArgsConstructor
public class FriendRequest {

    private final UUID author;

    private final long createdAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(15);

    public Profile getProfile() {
        return Engine.getProfileData().of(author);
    }

    public boolean hasExpired() {
        return expiresAt <= System.currentTimeMillis();
    }
}
