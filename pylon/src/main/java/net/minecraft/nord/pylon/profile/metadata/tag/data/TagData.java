package net.minecraft.nord.pylon.profile.metadata.tag.data;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.profile.metadata.tag.Tag;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;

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
