package br.com.nord.engine.profile.metadata.tag.data;

import lombok.Getter;
import lombok.Setter;
import br.com.nord.engine.profile.metadata.tag.Tag;
import br.com.nord.engine.profile.metadata.tag.builder.TagBuilder;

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
