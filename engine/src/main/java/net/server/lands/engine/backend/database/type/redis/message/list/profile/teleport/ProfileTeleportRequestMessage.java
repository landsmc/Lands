package net.server.lands.engine.backend.database.type.redis.message.list.profile.teleport;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;

import java.util.UUID;

@Getter
public class ProfileTeleportRequestMessage extends RedisMessage {

    private final UUID sender, receiver;

    public ProfileTeleportRequestMessage(UUID sender, UUID receiver) {
        super(Constant.REDIS_CHANNEL_PROFILE_TELEPORT_REQUEST_MESSAGE);

        this.sender = sender;
        this.receiver = receiver;
    }
}
