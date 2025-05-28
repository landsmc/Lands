package br.lands.dev.engine.backend.database.type.redis.message.list.account.command;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

import java.util.UUID;

@Getter
public class AccountCommandProcessMessage extends RedisMessage {

    private final UUID sender;
    private final String command;

    private final CommandServerType server;

    public AccountCommandProcessMessage(UUID sender, String command, CommandServerType server) {
        super(RedisChannel.ACCOUNT_COMMAND_PROCESS);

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
