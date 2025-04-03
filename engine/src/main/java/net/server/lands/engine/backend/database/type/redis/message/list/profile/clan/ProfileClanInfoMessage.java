package net.server.lands.engine.backend.database.type.redis.message.list.profile.clan;

import lombok.Getter;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.profile.Profile;

@Getter
public class ProfileClanInfoMessage extends RedisMessage {

    private final Profile profile;
    private final Clan clan;

    private final InfoType info;

    public ProfileClanInfoMessage(Profile profile, Clan clan, InfoType info) {
        super(RedisChannel.PROFILE_CLAN_INFO);

        this.profile = profile;
        this.clan = clan;

        this.info = info;
    }

    public enum InfoType {
        GENERAL, MEMBERS, TAG
    }
}
