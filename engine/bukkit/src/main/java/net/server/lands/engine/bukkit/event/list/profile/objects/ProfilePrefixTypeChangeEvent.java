package net.server.lands.engine.bukkit.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.bukkit.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.prefix.TagPrefix;

@Getter
public class ProfilePrefixTypeChangeEvent extends ProfileEvent {

    private final TagPrefix prefix;

    public ProfilePrefixTypeChangeEvent(Profile profile, TagPrefix prefix) {
        super(profile);

        this.prefix = prefix;
    }
}
