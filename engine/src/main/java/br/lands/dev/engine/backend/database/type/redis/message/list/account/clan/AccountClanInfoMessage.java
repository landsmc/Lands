package br.lands.dev.engine.backend.database.type.redis.message.list.account.clan;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class AccountClanInfoMessage extends RedisMessage {

    private final Account account;
    private final Clan clan;

    private final InfoType info;

    public AccountClanInfoMessage(Account account, Clan clan, InfoType info) {
        super(RedisChannel.ACCOUNT_CLAN_INFO);

        this.account = account;
        this.clan = clan;

        this.info = info;
    }

    public enum InfoType {
        GENERAL, MEMBERS, TAG
    }
}
