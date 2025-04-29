package net.server.lands.engine.bukkit.service.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.bukkit.service.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;

@Getter
public class ProfileNickChangeEvent extends ProfileEvent {

    private final String old, nick;

    public ProfileNickChangeEvent(Profile profile, String old, String nick) {
        super(profile);

        this.old = old;
        this.nick = nick;
    }
}
