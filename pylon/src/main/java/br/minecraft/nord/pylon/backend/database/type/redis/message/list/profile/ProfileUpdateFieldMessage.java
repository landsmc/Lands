package br.minecraft.nord.pylon.backend.database.type.redis.message.list.profile;

import com.google.gson.JsonElement;
import lombok.Getter;
import br.minecraft.nord.pylon.Constant;
import br.minecraft.nord.pylon.backend.database.type.redis.message.RedisMessage;
import br.minecraft.nord.pylon.profile.Profile;

@Getter
public class ProfileUpdateFieldMessage extends RedisMessage {

    private final Profile profile;

    private final String field;
    private final JsonElement value;

    public ProfileUpdateFieldMessage(Profile profile, String field, JsonElement value) {
        super(Constant.REDIS_CHANNEL_PROFILE_FIELD_UPDATE);

        this.profile = profile;

        this.field = field;
        this.value = value;
    }
}
