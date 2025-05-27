package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;
import br.lands.dev.engine.account.Account;

import java.lang.reflect.Field;

@Getter
public class AccountUpdateFieldEvent extends AccountEvent {

    private final Field field;
    private final Object old, value;

    public AccountUpdateFieldEvent(Account account, Field field, Object old, Object value) {
        super(account);

        this.field = field;

        this.old = old;
        this.value = value;
    }
}
