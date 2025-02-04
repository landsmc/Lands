package net.server.lands.engine.api.clan.metadata.tag;

import lombok.Getter;
import net.server.lands.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class ClanTag {

    private String lastTag = ClanTagCacheLoader.normal().id(), tag = ClanTagCacheLoader.normal().id();

    private final List<String> clanTags = new ArrayList<>(Collections.singletonList(ClanTagCacheLoader.normal().id()));

    private long updatedAt = -1L;

    public void change(String tag) {
        this.lastTag = getTag();
        this.tag = tag;

        this.updatedAt = System.currentTimeMillis();
    }

    public void addTag(String tag) {
        clanTags.add(tag.toUpperCase());
    }

    public void removeTag(String tag) {
        clanTags.removeIf(clanTag -> clanTag.equalsIgnoreCase(tag));
    }

    public boolean hasTag(String tag) {
        return clanTags.stream().anyMatch(clanTag -> clanTag.equalsIgnoreCase(tag));
    }
}
