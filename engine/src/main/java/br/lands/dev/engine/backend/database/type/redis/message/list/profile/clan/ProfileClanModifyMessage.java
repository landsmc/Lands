package br.lands.dev.engine.backend.database.type.redis.message.list.profile.clan;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ProfileClanModifyMessage extends RedisMessage {

    private final Account account;
    private final UUID clanId;

    public ProfileClanModifyMessage(Account account, UUID clanId) {
        super(RedisChannel.PROFILE_CLAN_MODIFY);

        this.account = account;
        this.clanId = clanId;
    }
}
