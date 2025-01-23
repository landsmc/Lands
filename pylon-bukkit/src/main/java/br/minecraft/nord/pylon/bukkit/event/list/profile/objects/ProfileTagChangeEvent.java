package br.minecraft.nord.pylon.bukkit.event.list.profile.objects;

import lombok.Getter;
import br.minecraft.nord.pylon.bukkit.event.list.profile.ProfileEvent;
import br.minecraft.nord.pylon.profile.Profile;
import br.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;

@Getter
public class ProfileTagChangeEvent extends ProfileEvent {

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeEvent(Profile profile, TagBuilder oldTag, TagBuilder tag) {
        super(profile);

        this.oldTag = oldTag;
        this.tag = tag;
    }
}
