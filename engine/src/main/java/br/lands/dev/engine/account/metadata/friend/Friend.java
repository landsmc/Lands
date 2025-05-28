package br.lands.dev.engine.account.metadata.friend;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Friend {

    private final UUID id;

    private final long createdAt = System.currentTimeMillis();

    public String getName() {
        Account account = getProfile();

        return account != null ? account.getName() : "...";
    }

    public Account getProfile() {
        return Engine.getAccountData().of(id);
    }
}
