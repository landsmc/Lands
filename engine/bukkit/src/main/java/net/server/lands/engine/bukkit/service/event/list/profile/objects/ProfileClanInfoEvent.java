package net.server.lands.engine.bukkit.service.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.bukkit.service.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;

@Getter
public class ProfileClanInfoEvent extends ProfileEvent {

    private final Clan clan;
    private final ProfileClanInfoMessage.InfoType info;

    public ProfileClanInfoEvent(Profile profile, Clan clan, ProfileClanInfoMessage.InfoType info) {
        super(profile);

        this.clan = clan;
        this.info = info;
    }
}
