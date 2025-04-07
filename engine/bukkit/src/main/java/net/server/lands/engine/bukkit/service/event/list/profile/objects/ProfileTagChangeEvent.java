package net.server.lands.engine.bukkit.service.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.bukkit.service.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;

@Getter
public class ProfileTagChangeEvent extends ProfileEvent {

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeEvent(Profile profile, TagBuilder oldTag, TagBuilder tag) {
        super(profile);

        this.oldTag = oldTag;
        this.tag = tag;
    }
}
