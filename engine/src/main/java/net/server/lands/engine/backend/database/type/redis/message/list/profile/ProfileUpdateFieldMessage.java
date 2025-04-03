package net.server.lands.engine.backend.database.type.redis.message.list.profile;

import com.google.gson.JsonElement;
import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.profile.Profile;

@Getter
public class ProfileUpdateFieldMessage extends RedisMessage {

    private final Profile profile;

    private final String field;
    private final JsonElement value;

    public ProfileUpdateFieldMessage(Profile profile, String field, JsonElement value) {
        super(RedisChannel.PROFILE_UPDATE_FIELD);

        this.profile = profile;

        this.field = field;
        this.value = value;
    }
}
