package net.minecraft.nord.pylon.profile.metadata.group;

import lombok.Builder;
import lombok.Getter;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.profile.metadata.assignment.Assignment;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;

import java.util.UUID;

@Getter
@Builder
public class Group {

    private final GroupType type;
    @Builder.Default
    private final Assignment assignment = Assignment.AUTO;

    @Builder.Default
    private final UUID author = Constant.CONSOLE_ID;

    @Builder.Default
    private final long expiresAt = -1L, createdAt = System.currentTimeMillis();

    public boolean isTemporary() {
        return expiresAt > -1L;
    }

    public boolean hasExpired() {
        return isTemporary() && expiresAt <= System.currentTimeMillis();
    }
}
