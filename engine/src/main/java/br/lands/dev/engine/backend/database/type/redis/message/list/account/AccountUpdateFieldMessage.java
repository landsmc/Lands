package br.lands.dev.engine.backend.database.type.redis.message.list.account;

import com.google.gson.JsonElement;
import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.Account;

@Getter
public class AccountUpdateFieldMessage extends RedisMessage {

    private final Account account;

    private final String field;
    private final JsonElement value;

    public AccountUpdateFieldMessage(Account account, String field, JsonElement value) {
        super(RedisChannel.ACCOUNT_UPDATE_FIELD);

        this.account = account;

        this.field = field;
        this.value = value;
    }
}
