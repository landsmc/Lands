package br.com.nord.engine.api.clan.metadata;

import br.com.nord.engine.api.clan.metadata.tag.ClanTag;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClanMetadata {

    private ClanTag clanTag = new ClanTag();

    private final long createdAt = System.currentTimeMillis();
}
