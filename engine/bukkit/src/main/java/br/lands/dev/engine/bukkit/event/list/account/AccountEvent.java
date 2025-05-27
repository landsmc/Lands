package br.lands.dev.engine.bukkit.event.list.account;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.event.EventHandler;

@Getter
@AllArgsConstructor
public class AccountEvent extends EventHandler {
    private final Account account;
}
