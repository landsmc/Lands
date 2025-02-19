package net.server.lands.engine.backend.database.type.redis.message.list.profile.nick;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
public class ProfileNickChangeMessage extends RedisMessage {

    private final UUID sender;
    private final String name;

    public ProfileNickChangeMessage(Profile profile, String name) {
        super(Constant.REDIS_CHANNEL_PROFILE_NICK_CHANGE);

        this.sender = profile.getId();
        this.name = name;
    }
}
