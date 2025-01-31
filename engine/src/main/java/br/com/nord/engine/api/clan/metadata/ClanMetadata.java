package br.com.nord.engine.api.clan.metadata;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClanMetadata {

    private final long createdAt = System.currentTimeMillis();
}
