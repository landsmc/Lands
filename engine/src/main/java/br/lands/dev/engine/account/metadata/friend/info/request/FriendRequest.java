package br.lands.dev.engine.account.metadata.friend.info.request;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@RequiredArgsConstructor
public class FriendRequest {

    private final UUID author;

    private final long createdAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(15);

    public Account getProfile() {
        return Engine.getAccountData().of(author);
    }

    public boolean hasExpired() {
        return expiresAt <= System.currentTimeMillis();
    }
}
