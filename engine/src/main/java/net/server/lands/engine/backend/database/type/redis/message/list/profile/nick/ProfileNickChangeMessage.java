package net.server.lands.engine.backend.database.type.redis.message.list.profile.nick;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;

import java.util.UUID;

@Getter
public class ProfileNickChangeMessage extends RedisMessage {

    private final UUID sender;
    private final String name;

    private final Server server;

    public ProfileNickChangeMessage(Profile profile, String name, Server server) {
        super(Constant.REDIS_CHANNEL_PROFILE_NICK_CHANGE);

        this.sender = profile.getId();
        this.name = name;

        this.server = server;
    }

    public boolean isSameServer() {
        return Engine.getLocalServer().equals(server);
    }
}
