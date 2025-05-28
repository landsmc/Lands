package br.lands.dev.engine.backend.database.type.redis.message.list.account.tag;

import lombok.Getter;
import lombok.ToString;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;

import java.util.UUID;

@Getter
@ToString
public class AccountTagChangeMessage extends RedisMessage {

    private final UUID id;

    private final TagBuilder oldTag, tag;

    public AccountTagChangeMessage(UUID id, TagBuilder oldTag, TagBuilder tag) {
        super(RedisChannel.ACCOUNT_TAG_CHANGE);

        this.id = id;

        this.oldTag = oldTag;
        this.tag = tag;
    }

}
