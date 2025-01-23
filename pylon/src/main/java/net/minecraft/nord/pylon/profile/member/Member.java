package net.minecraft.nord.pylon.profile.member;

import lombok.Getter;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.profile.Profile;

import java.util.UUID;

@Getter
public abstract class Member {

    private final UUID id;

    private final long createdAt;

    public Member(UUID id) {
        this.id = id;

        this.createdAt = System.currentTimeMillis();
    }

    public abstract void save(String... fields);

    public String getName() {
        Profile profile = Pylon.getProfileData().of(id, false);

        return profile != null ? profile.getName() : "...";
    }
}
