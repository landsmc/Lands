package net.server.lands.engine.backend.database.type.redis.message.list.profile.clan;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
public class ProfileClanModifyMessage extends RedisMessage {

    private final Profile profile;
    private final UUID clanId;

    public ProfileClanModifyMessage(Profile profile, UUID clanId) {
        super(Constant.REDIS_CHANNEL_PROFILE_CLAN_MODIFY);

        this.profile = profile;
        this.clanId = clanId;
    }
}
