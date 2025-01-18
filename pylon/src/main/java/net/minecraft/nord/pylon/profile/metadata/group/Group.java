package net.minecraft.nord.pylon.profile.metadata.group;

import lombok.Builder;
import lombok.Getter;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.assignment.Assignment;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class Group {

    private final String id;
    @Builder.Default
    private final Assignment assignment = Assignment.AUTO;

    @Builder.Default
    private final UUID author = Constant.CONSOLE_ID;

    @Builder.Default
    private final long expiresAt = -1L, createdAt = System.currentTimeMillis();

    public GroupType getType() {
        return GroupType.fromName(id);
    }

    public String getName() {
        return getType().getName();
    }

    public String getAuthorName() {
        if (author.equals(Constant.CONSOLE_ID)) return "CONSOLE";

        Profile profile = Pylon.getProfileData().of(author, false);

        return profile != null ? profile.getName() : "...";
    }

    public String getColoredName() {
        return getType().getColoredName();
    }

    public List<String> getPermissions() {
        return getType().getPermissions();
    }

    public boolean isTemporary() {
        return expiresAt > -1L;
    }

    public boolean hasExpired() {
        return isTemporary() && expiresAt <= System.currentTimeMillis();
    }
}
