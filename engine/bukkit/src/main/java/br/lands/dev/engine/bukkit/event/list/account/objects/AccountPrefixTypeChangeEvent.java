package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.tag.prefix.TagPrefix;

@Getter
public class AccountPrefixTypeChangeEvent extends AccountEvent {

    private final TagPrefix prefix;

    public AccountPrefixTypeChangeEvent(Account account, TagPrefix prefix) {
        super(account);

        this.prefix = prefix;
    }
}
