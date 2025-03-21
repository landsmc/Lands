package net.server.lands.engine.backend.database.type.redis.message.list.profile.friend;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;

import java.util.UUID;

@Getter
public class ProfileFriendSeeMessage extends RedisMessage {

    private final UUID id;

    public ProfileFriendSeeMessage(UUID id) {
        super(Constant.REDIS_CHANNEL_PROFILE_FRIEND_SEE_MESSAGE);

        this.id = id;
    }
}
