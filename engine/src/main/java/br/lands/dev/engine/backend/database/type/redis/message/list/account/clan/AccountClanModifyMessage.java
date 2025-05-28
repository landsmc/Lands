package br.lands.dev.engine.backend.database.type.redis.message.list.account.clan;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class AccountClanModifyMessage extends RedisMessage {

    private final Account account;
    private final UUID clanId;

    public AccountClanModifyMessage(Account account, UUID clanId) {
        super(RedisChannel.ACCOUNT_CLAN_MODIFY);

        this.account = account;
        this.clanId = clanId;
    }
}
