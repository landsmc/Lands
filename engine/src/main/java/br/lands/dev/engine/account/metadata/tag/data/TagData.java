package br.lands.dev.engine.account.metadata.tag.data;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;

@Getter
@Setter
public class TagData {

    private String lastId = Tag.DEFAULT.getId(),
            id = Tag.DEFAULT.getId();

    private long changedAt = System.currentTimeMillis();

    public void change(TagBuilder builder) {
        this.lastId = getId();
        this.id = builder.getId();

        this.changedAt = System.currentTimeMillis();
    }
}
