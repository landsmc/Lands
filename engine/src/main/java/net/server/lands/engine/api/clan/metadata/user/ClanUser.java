package net.server.lands.engine.api.clan.metadata.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.metadata.user.role.ClanRole;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
@Setter
@RequiredArgsConstructor
public class ClanUser {

    private final UUID id;

    private ClanRole role = ClanRole.DEFAULT;

    private final long joinedAt = System.currentTimeMillis();

    public ClanUser(UUID id, ClanRole role) {
        this(id);

        this.role = role;
    }

    public Profile getProfile() {
        return Engine.getProfileData().of(id, false);
    }

    public String getName() {
        Profile profile = getProfile();

        return profile != null ? profile.getName() : "...";
    }

    public String getColoredName() {
        return role.getColor() + getName();
    }
}
