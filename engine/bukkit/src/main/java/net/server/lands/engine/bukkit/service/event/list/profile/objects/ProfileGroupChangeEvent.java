package net.server.lands.engine.bukkit.service.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.bukkit.service.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.cache.TagCacheLoader;

@Getter
public class ProfileGroupChangeEvent extends ProfileEvent {

    private final ProfileGroupChangeMessage.ChangeType change;

    private final Group group;

    private final boolean refresh;

    public ProfileGroupChangeEvent(Profile profile, ProfileGroupChangeMessage.ChangeType change, Group group, boolean refresh) {
        super(profile);

        this.change = change;
        this.group = group;

        this.refresh = refresh;
    }

    public boolean isChange(ProfileGroupChangeMessage.ChangeType change) {
        return this.change == change;
    }

    public TagBuilder getTag() {
        return TagCacheLoader.from(tag -> tag.getGroup().equals(group.getType()));
    }
}
