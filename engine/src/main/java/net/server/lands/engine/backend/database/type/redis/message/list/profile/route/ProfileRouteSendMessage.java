package net.server.lands.engine.backend.database.type.redis.message.list.profile.route;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.route.Route;

import java.util.UUID;

@Getter
public class ProfileRouteSendMessage extends RedisMessage {

    private final UUID sender;

    private final Route route;

    public ProfileRouteSendMessage(Profile profile, Route route) {
        super(RedisChannel.PROFILE_ROUTE_SEND);

        this.sender = profile.getId();
        this.route = route;
    }
}
