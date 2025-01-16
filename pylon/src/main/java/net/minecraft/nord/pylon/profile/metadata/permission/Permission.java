package net.minecraft.nord.pylon.profile.metadata.permission;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Permission {

    private final String key;
    private final UUID author;

    private final long expiresAt, createdAt = System.currentTimeMillis();

    public boolean isTemporary() {
        return expiresAt > -1L;
    }

    public boolean hasExpired() {
        return isTemporary() && expiresAt <= System.currentTimeMillis();
    }
}
