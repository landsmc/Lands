package net.server.lands.engine.backend.database.type.redis.message.list.profile.group;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;

import java.util.UUID;

@Getter
public class ProfileGroupChangeMessage extends RedisMessage {

    private final UUID id;
    private final ChangeType change;

    private final Group mainGroup, group;

    private final boolean refresh;

    public ProfileGroupChangeMessage(Profile profile, ChangeType change, Group mainGroup, Group group, boolean refresh) {
        super(RedisChannel.PROFILE_GROUP_CHANGE);

        this.id = profile.getId();
        this.change = change;

        this.mainGroup = mainGroup;
        this.group = group;

        this.refresh = refresh;
    }

    public enum ChangeType {
        ASSIGNMENT, REMOVAL
    }
}
