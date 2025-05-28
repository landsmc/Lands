package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.group.AccountGroupChangeMessage;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;

@Getter
public class AccountGroupChangeEvent extends AccountEvent {

    private final AccountGroupChangeMessage.ChangeType change;

    private final Group group;

    private final boolean refresh;

    public AccountGroupChangeEvent(Account account, AccountGroupChangeMessage.ChangeType change, Group group, boolean refresh) {
        super(account);

        this.change = change;
        this.group = group;

        this.refresh = refresh;
    }

    public boolean isChange(AccountGroupChangeMessage.ChangeType change) {
        return this.change == change;
    }

    public TagBuilder getTag() {
        return TagCacheLoader.from(tag -> tag.getGroup().equals(group.getType()));
    }
}
