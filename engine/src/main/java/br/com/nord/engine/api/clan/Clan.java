package br.com.nord.engine.api.clan;

import br.com.nord.engine.api.clan.metadata.ClanMetadata;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Clan {

    private final UUID id;

    private String name, tag;

    private ClanMetadata metadata;

    public Clan(UUID id, String name, String tag) {
        this.id = id;

        this.name = name;
        this.tag = tag;

        this.metadata = new ClanMetadata();
    }

    protected void save(String... fields) {
        for (String field : fields) {

        }
    }

    public void setName(String name) {
        this.name = name;
        save("name");
    }

    public void setTag(String tag) {
        this.tag = tag;
        save("tag");
    }

    // Metadata
    public void updateMetadata(ClanMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }
}
