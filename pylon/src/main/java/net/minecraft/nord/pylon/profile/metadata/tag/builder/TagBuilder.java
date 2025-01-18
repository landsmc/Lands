package net.minecraft.nord.pylon.profile.metadata.tag.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import net.md_5.bungee.api.ChatColor;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.enums.TagCategory;
import net.minecraft.nord.pylon.util.Util;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@ToString
public class TagBuilder {

    private final String name, prefix, order;
    private final ChatColor color;

    private final TagCategory category;

    @Builder.Default
    private final List<String> aliases = new ArrayList<>();

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    public static TagBuilder staff(String name, String prefix, String order, ChatColor color, List<String> aliases) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .order(order)
                .color(color)
                .aliases(aliases)
                .build();
    }

    public static TagBuilder exclusive(String name, String prefix, String order, ChatColor color, List<String> aliases, long createdAt) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .order(order)
                .color(color)
                .category(TagCategory.EXCLUSIVE)
                .aliases(aliases)
                .createdAt(createdAt)
                .build();
    }

    public String getId() {
        return getName().toUpperCase();
    }

    public String getPrefix() {
        return Util.color(prefix);
    }

    public String getPermission() {
        return "tag." + name.toLowerCase();
    }
}
