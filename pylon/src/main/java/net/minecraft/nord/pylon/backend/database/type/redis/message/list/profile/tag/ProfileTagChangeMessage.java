package net.minecraft.nord.pylon.backend.database.type.redis.message.list.profile.tag;

import lombok.Getter;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.backend.database.type.redis.message.RedisMessage;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;

import java.util.UUID;

@Getter
public class ProfileTagChangeMessage extends RedisMessage {

    private final UUID id;

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeMessage(Profile profile, TagBuilder oldTag, TagBuilder tag) {
        super(Constant.REDIS_CHANNEL_PROFILE_TAG_CHANGE);

        this.id = profile.getId();

        this.oldTag = oldTag;
        this.tag = tag;
    }

}
