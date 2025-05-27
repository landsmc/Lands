package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;

@Getter
public class AccountTagChangeEvent extends AccountEvent {

    private final TagBuilder oldTag, tag;

    public AccountTagChangeEvent(Account account, TagBuilder oldTag, TagBuilder tag) {
        super(account);

        this.oldTag = oldTag;
        this.tag = tag;
    }
}
