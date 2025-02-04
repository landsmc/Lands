package net.server.lands.engine.api.clan.metadata;

import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.clan.metadata.toggle.ClanToggle;
import net.server.lands.engine.api.clan.metadata.user.ClanUser;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class ClanMetadata {

    private UUID author;

    private ClanTag clanTag = new ClanTag();
    private ClanToggle toggle = new ClanToggle();

    private int maxSlots = 12, power = 0;

    private final Map<UUID, ClanUser> users = new ConcurrentHashMap<>();

    private final long createdAt = System.currentTimeMillis();
}
