package net.server.lands.engine.api.clan.metadata.invite;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ClanInvite {

    private final UUID sender, receiver;

    private final UUID clanId;

    private final long sentAt = System.currentTimeMillis();

    public Clan getClan() {
        return Engine.getClanData().fromId(clanId, false);
    }
}
