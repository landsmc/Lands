package br.lands.dev.engine.backend.database.type.redis.message.list.account.nick;

import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.server.Server;

import java.util.UUID;

@Getter
public class AccountNickChangeMessage extends RedisMessage {

    private final UUID sender;
    private final String name;

    private final Server server;

    public AccountNickChangeMessage(Account account, String name, Server server) {
        super(RedisChannel.ACCOUNT_NICK_CHANGE);

        this.sender = account.getId();
        this.name = name;

        this.server = server;
    }

    public boolean isSameServer() {
        return Engine.getLocalServer().equals(server);
    }
}
