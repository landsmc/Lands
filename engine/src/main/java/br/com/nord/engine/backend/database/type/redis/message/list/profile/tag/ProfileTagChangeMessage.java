package br.com.nord.engine.backend.database.type.redis.message.list.profile.tag;

import lombok.Getter;
import br.com.nord.engine.Constant;
import br.com.nord.engine.backend.database.type.redis.message.RedisMessage;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.profile.metadata.tag.builder.TagBuilder;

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
