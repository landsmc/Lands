package net.server.lands.engine.backend.database.type.redis.message.list.server;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;

@Getter
public class ServerCommandMessage extends RedisMessage {

    private final String command;
    private final ProfileCommandProcessMessage.CommandServerType server;

    public ServerCommandMessage(String command, ProfileCommandProcessMessage.CommandServerType server) {
        super(RedisChannel.SERVER_COMMAND);

        this.command = command;
        this.server = server;
    }
}
