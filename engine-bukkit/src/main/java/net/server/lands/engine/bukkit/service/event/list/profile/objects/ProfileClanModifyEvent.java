package net.server.lands.engine.bukkit.service.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.bukkit.service.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
public class ProfileClanModifyEvent extends ProfileEvent {

    private final Clan clan;

    public ProfileClanModifyEvent(Profile profile, UUID clanId) {
        super(profile);

        this.clan = !clanId.equals(Constant.CONSOLE_ID)
                ? Engine.getClanData().fromId(clanId, false)
                : null;
    }

    public boolean isValid() {
        return clan != null;
    }
}
