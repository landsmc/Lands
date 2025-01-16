package net.minecraft.nord.pylon.profile.metadata;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.profile.metadata.group.data.GroupData;

@Getter
@Setter
public class ProfileMetadata {

    private GroupData groupData = new GroupData();

    private long lastJoin = System.currentTimeMillis();
    private final long createdAt = System.currentTimeMillis();
}
