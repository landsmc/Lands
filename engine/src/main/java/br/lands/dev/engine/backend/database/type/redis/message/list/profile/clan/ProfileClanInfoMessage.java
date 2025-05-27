package br.lands.dev.engine.backend.database.type.redis.message.list.profile.clan;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class ProfileClanInfoMessage extends RedisMessage {

    private final Account account;
    private final Clan clan;

    private final InfoType info;

    public ProfileClanInfoMessage(Account account, Clan clan, InfoType info) {
        super(RedisChannel.PROFILE_CLAN_INFO);

        this.account = account;
        this.clan = clan;

        this.info = info;
    }

    public enum InfoType {
        GENERAL, MEMBERS, TAG
    }
}
