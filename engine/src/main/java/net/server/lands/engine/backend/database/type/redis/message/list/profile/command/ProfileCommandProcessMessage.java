package net.server.lands.engine.backend.database.type.redis.message.list.profile.command;

import lombok.Getter;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class ProfileCommandProcessMessage extends RedisMessage {

    private final UUID sender;
    private final String command;

    private final CommandServerType server;

    public ProfileCommandProcessMessage(UUID sender, String command, CommandServerType server) {
        super(RedisChannel.PROFILE_COMMAND_PROCESS);

        this.sender = sender;
        this.command = command;

        this.server = server;
    }

    public boolean isServer(CommandServerType server) {
        return this.server == server;
    }

    public enum CommandServerType {
        BUKKIT, PROXY
    }
}
