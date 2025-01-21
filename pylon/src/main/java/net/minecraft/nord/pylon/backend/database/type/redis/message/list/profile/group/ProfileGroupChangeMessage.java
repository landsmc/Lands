package net.minecraft.nord.pylon.backend.database.type.redis.message.list.profile.group;

import lombok.Getter;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.backend.database.type.redis.message.RedisMessage;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.group.Group;

import java.util.UUID;

@Getter
public class ProfileGroupChangeMessage extends RedisMessage {

    private final UUID id;
    private final ChangeType change;

    private final Group group;

    public ProfileGroupChangeMessage(Profile profile, ChangeType change, Group group) {
        super(Constant.REDIS_CHANNEL_PROFILE_GROUP_CHANGE);

        this.id = profile.getId();
        this.change = change;

        this.group = group;
    }

    public enum ChangeType {
        ASSIGNMENT, REMOVAL
    }
}
