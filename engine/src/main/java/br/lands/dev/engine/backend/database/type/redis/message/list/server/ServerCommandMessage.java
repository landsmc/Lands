package br.lands.dev.engine.backend.database.type.redis.message.list.server;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;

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
