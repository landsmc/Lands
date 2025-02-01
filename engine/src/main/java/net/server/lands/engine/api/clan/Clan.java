package net.server.lands.engine.api.clan;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.metadata.ClanMetadata;
import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import lombok.Getter;
import net.server.lands.engine.api.clan.metadata.toggle.ClanToggle;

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
        for (String field : fields)
            Engine.getClanData().update(this, field);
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

    // Clan Tag
    public ClanTag getClanTag() {
        return metadata.getClanTag();
    }

    public void setClanTag(ClanTagBuilder tag) {
        getClanTag().change(tag.id());
        updateMetadata(metadata);
    }

    // Toggle
    public ClanToggle getToggle() {
        return metadata.getToggle();
    }

    public void updateToggle(ClanToggle toggle) {
        metadata.setToggle(toggle);
        updateMetadata(metadata);
    }
}
