package br.lands.dev.engine.bukkit.event.list.account.objects;

import lombok.Getter;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.bukkit.event.list.account.AccountEvent;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

@Getter
public class AccountClanModifyEvent extends AccountEvent {

    private final Clan clan;

    public AccountClanModifyEvent(Account account, UUID clanId) {
        super(account);

        this.clan = !clanId.equals(Constant.CONSOLE_ID)
                ? Engine.getClanData().fromId(clanId, false)
                : null;
    }

    public boolean isValid() {
        return clan != null;
    }
}
