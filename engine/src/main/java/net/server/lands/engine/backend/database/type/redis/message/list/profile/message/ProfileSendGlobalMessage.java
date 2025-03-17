package net.server.lands.engine.backend.database.type.redis.message.list.profile.message;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;

import java.util.UUID;

@Getter
public class ProfileSendGlobalMessage extends RedisMessage {

    private final UUID id;
    private final String message;

    public ProfileSendGlobalMessage(UUID id, String message) {
        super(Constant.REDIS_CHANNEL_PROFILE_SEND_GLOBAL_MESSAGE);

        this.id = id;
        this.message = message;
    }
}
