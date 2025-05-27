package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;
import br.lands.dev.engine.account.Account;

@Getter
public class AccountNickChangeEvent extends AccountEvent {

    private final String old, nick;

    public AccountNickChangeEvent(Account account, String old, String nick) {
        super(account);

        this.old = old;
        this.nick = nick;
    }
}
