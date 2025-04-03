package net.server.lands.engine.backend.database.type.redis.message.list.profile.teleport;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ProfileTeleportRequestMessage extends RedisMessage {

    private final UUID sender, receiver;

    public ProfileTeleportRequestMessage(UUID sender, UUID receiver) {
        super(RedisChannel.PROFILE_TELEPORT_REQUEST);

        this.sender = sender;
        this.receiver = receiver;
    }
}
