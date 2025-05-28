package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.clan.AccountClanInfoMessage;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;

@Getter
public class AccountClanInfoEvent extends AccountEvent {

    private final Clan clan;
    private final AccountClanInfoMessage.InfoType info;

    public AccountClanInfoEvent(Account account, Clan clan, AccountClanInfoMessage.InfoType info) {
        super(account);

        this.clan = clan;
        this.info = info;
    }
}
