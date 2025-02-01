package net.server.lands.engine.api.clan.metadata;

import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.clan.metadata.toggle.ClanToggle;

@Getter
@Setter
public class ClanMetadata {

    private ClanTag clanTag = new ClanTag();

    private ClanToggle toggle = new ClanToggle();

    private final long createdAt = System.currentTimeMillis();
}
