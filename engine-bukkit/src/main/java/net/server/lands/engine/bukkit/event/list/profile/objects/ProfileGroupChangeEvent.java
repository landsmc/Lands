package net.server.lands.engine.bukkit.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.bukkit.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;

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
