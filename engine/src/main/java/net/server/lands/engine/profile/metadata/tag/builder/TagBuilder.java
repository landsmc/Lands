package net.server.lands.engine.profile.metadata.tag.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;
import net.server.lands.engine.util.Util;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@ToString
public class TagBuilder {

    private final String name, prefix, order;
    private final ChatColor color;

    @Builder.Default
    private final TagCategory category = TagCategory.NONE;
    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final List<String> aliases = new ArrayList<>();

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    public static TagBuilder staff(String name, String prefix, String order, GroupType group, ChatColor color, List<String> aliases) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .category(TagCategory.STAFF)
                .order(order)
                .group(group)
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

    public static TagBuilder exclusive(String name, String prefix, String order, GroupType group, ChatColor color, List<String> aliases) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .order(order)
                .color(color)
                .category(TagCategory.EXCLUSIVE)
                .aliases(aliases)
                .group(group)
                .build();
    }

    public static TagBuilder vip(String name, String prefix, String order, GroupType group, ChatColor color, List<String> aliases, long createdAt) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .order(order)
                .color(color)
                .group(group)
                .category(TagCategory.VIP)
                .aliases(aliases)
                .createdAt(createdAt)
                .build();
    }

    public String getId() {
        return getName().toUpperCase();
    }

    public String getColoredName() {
        return color + name;
    }

    public String getPrefix() {
        return Util.color(prefix);
    }

    public boolean isCategory(TagCategory category) {
        return this.category == category;
    }

    public boolean has(Profile profile) {
        if (profile.hasPermission(getPermission())) return true;

        if (category.equals(TagCategory.COLORED)) return false;
        if (category.equals(TagCategory.EXCLUSIVE) && !profile.hasGroup(GroupType.ADMIN)) return false;

        return profile.hasGroup(getGroup());
    }

    public String getPermission() {
        return "tag." + name.toLowerCase();
    }
}
