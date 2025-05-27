package br.lands.dev.engine.account.metadata.block;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Block {

    private final UUID id;
    private final long createdAt = System.currentTimeMillis();

    public String getName() {
        Account account = Engine.getProfileData().of(id);

        return account != null ? account.getName() : "...";
    }
}
