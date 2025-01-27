package br.com.nord.engine.backend.database.type.redis.message.list.profile.group;

import lombok.Getter;
import br.com.nord.engine.Constant;
import br.com.nord.engine.backend.database.type.redis.message.RedisMessage;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.profile.metadata.group.Group;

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
