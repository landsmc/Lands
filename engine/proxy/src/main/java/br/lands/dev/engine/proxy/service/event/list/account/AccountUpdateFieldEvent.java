package br.lands.dev.engine.proxy.service.event.list.account;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.proxy.service.event.EventHandler;

import java.lang.reflect.Field;

@Getter
@AllArgsConstructor
public class AccountUpdateFieldEvent extends EventHandler {

    private final Account account;

    private final Field field;
    private final Object old, value;
}
