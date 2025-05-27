package br.lands.dev.engine.backend.database.type.redis.message.list.profile;

import com.google.gson.JsonElement;
import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.Account;

@Getter
public class ProfileUpdateFieldMessage extends RedisMessage {

    private final Account account;

    private final String field;
    private final JsonElement value;

    public ProfileUpdateFieldMessage(Account account, String field, JsonElement value) {
        super(RedisChannel.PROFILE_UPDATE_FIELD);

        this.account = account;

        this.field = field;
        this.value = value;
    }
}
