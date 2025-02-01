package net.server.lands.engine.api.clan.metadata.tag;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ClanTag {

    private String lastTag = "", tag = "";

    private List<String> clanTags = new ArrayList<>();

    private long updatedAt = -1L;

    public void change(String tag) {
        this.lastTag = getTag();
        this.tag = tag;

        this.updatedAt = System.currentTimeMillis();
    }
}
