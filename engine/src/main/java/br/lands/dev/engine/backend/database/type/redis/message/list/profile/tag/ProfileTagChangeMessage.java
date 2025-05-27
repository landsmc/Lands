package br.lands.dev.engine.backend.database.type.redis.message.list.profile.tag;

import lombok.Getter;
import lombok.ToString;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;

import java.util.UUID;

@Getter
@ToString
public class ProfileTagChangeMessage extends RedisMessage {

    private final UUID id;

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeMessage(UUID id, TagBuilder oldTag, TagBuilder tag) {
        super(RedisChannel.PROFILE_TAG_CHANGE);

        this.id = id;

        this.oldTag = oldTag;
        this.tag = tag;
    }

}
