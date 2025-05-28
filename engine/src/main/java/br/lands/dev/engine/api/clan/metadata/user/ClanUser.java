package br.lands.dev.engine.api.clan.metadata.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.metadata.user.role.ClanRole;

import java.util.UUID;

@Getter
@Setter
@RequiredArgsConstructor
public class ClanUser {

    private final UUID id;

    private ClanRole role = ClanRole.DEFAULT;

    private final long joinedAt = System.currentTimeMillis();

    public ClanUser(UUID id, ClanRole role) {
        this(id);

        this.role = role;
    }

    public Account getProfile() {
        return Engine.getAccountData().of(id, false);
    }

    public String getName() {
        Account account = getProfile();

        return account != null ? account.getName() : "...";
    }

    public String getColoredName() {
        return role.getColor() + getName();
    }
}
