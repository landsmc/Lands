package br.lands.dev.engine.backend.database.type.redis.message.list.profile.message;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ProfileSendGlobalMessage extends RedisMessage {

    private final UUID id;
    private final String message;

    public ProfileSendGlobalMessage(UUID id, String message) {
        super(RedisChannel.PROFILE_SEND_GLOBAL);

        this.id = id;
        this.message = message;
    }
}
