package net.server.lands.engine.backend.database.type.redis.message.list.profile.tag;

import lombok.Getter;
import lombok.ToString;
import net.server.lands.engine.Constant;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;

import java.util.UUID;

@Getter
@ToString
public class ProfileTagChangeMessage extends RedisMessage {

    private final UUID id;

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeMessage(UUID id, TagBuilder oldTag, TagBuilder tag) {
        super(Constant.REDIS_CHANNEL_PROFILE_TAG_CHANGE);

        this.id = id;

        this.oldTag = oldTag;
        this.tag = tag;
    }

}
