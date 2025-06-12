package br.lands.dev.engine.backend.database.type.redis.message.list.account.group;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.account.metadata.group.Group;

import java.util.UUID;

@Getter
public class AccountGroupChangeMessage extends RedisMessage {

    private final Account account;
    private final ChangeType change;

    private final Group mainGroup, group;

    private final boolean refresh;

    public AccountGroupChangeMessage(Account account, ChangeType change, Group mainGroup, Group group, boolean refresh) {
        super(RedisChannel.ACCOUNT_GROUP_CHANGE);

        this.account = account;
        this.change = change;

        this.mainGroup = mainGroup;
        this.group = group;

        this.refresh = refresh;
    }

    public enum ChangeType {
        ASSIGNMENT, REMOVAL
    }
}
