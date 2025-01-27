package br.com.nord.engine.bukkit.event.list.profile.objects;

import lombok.Getter;
import br.com.nord.engine.bukkit.event.list.profile.ProfileEvent;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.profile.metadata.tag.builder.TagBuilder;

@Getter
public class ProfileTagChangeEvent extends ProfileEvent {

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeEvent(Profile profile, TagBuilder oldTag, TagBuilder tag) {
        super(profile);

        this.oldTag = oldTag;
        this.tag = tag;
    }
}
