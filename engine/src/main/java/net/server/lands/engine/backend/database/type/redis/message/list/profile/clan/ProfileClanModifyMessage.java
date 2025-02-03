package net.server.lands.engine.backend.database.type.redis.message.list.profile.clan;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.profile.Profile;

@Getter
public class ProfileClanModifyMessage extends RedisMessage {

    private final Profile profile;
    private final Clan clan;

    public ProfileClanModifyMessage(Profile profile, Clan clan) {
        super(Constant.REDIS_CHANNEL_PROFILE_CLAN_MODIFY);

        this.profile = profile;
        this.clan = clan;
    }

    public boolean isValid() {
        return clan != null;
    }
}
