package net.minecraft.nord.pylon.bukkit.event.list.profile.objects;

import lombok.Getter;
import net.minecraft.nord.pylon.bukkit.event.list.profile.ProfileEvent;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;

@Getter
public class ProfileTagChangeEvent extends ProfileEvent {

    private final TagBuilder oldTag, tag;

    public ProfileTagChangeEvent(Profile profile, TagBuilder oldTag, TagBuilder tag) {
        super(profile);

        this.oldTag = oldTag;
        this.tag = tag;
    }
}
