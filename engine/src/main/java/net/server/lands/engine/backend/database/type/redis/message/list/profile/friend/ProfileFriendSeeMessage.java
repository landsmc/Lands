package net.server.lands.engine.backend.database.type.redis.message.list.profile.friend;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ProfileFriendSeeMessage extends RedisMessage {

    private final UUID id;

    public ProfileFriendSeeMessage(UUID id) {
        super(RedisChannel.PROFILE_FRIEND_SEE);

        this.id = id;
    }
}
