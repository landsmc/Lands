package br.minecraft.nord.engine.bukkit.event.list.profile.objects;

import lombok.Getter;
import br.minecraft.nord.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import br.minecraft.nord.engine.bukkit.event.list.profile.ProfileEvent;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.profile.metadata.group.Group;

@Getter
public class ProfileGroupChangeEvent extends ProfileEvent {

    private final ProfileGroupChangeMessage.ChangeType change;

    private final Group group;

    public ProfileGroupChangeEvent(Profile profile, ProfileGroupChangeMessage.ChangeType change, Group group) {
        super(profile);

        this.change = change;
        this.group = group;
    }

    public boolean isChange(ProfileGroupChangeMessage.ChangeType change) {
        return this.change == change;
    }
}
