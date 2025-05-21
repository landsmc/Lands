package net.server.lands.engine.profile.metadata.tag.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.packet.PacketBuilder;
import net.server.lands.engine.api.packet.cache.PacketCacheLoader;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;
import net.server.lands.engine.profile.metadata.tag.prefix.TagPrefix;
import net.server.lands.engine.util.Util;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@ToString
public class TagBuilder {

    private final String name, prefix, order;
    private final String color;

    @Builder.Default
    private final TagCategory category = TagCategory.NONE;

    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final String packet = "";

    @Builder.Default
    private final List<String> aliases = new ArrayList<>();

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    @Override
    public boolean equals(Object tagObj) {
        if (tagObj == null) return false;

        TagBuilder builder = (TagBuilder) tagObj;

        return builder.getName().equalsIgnoreCase(name);
    }

    public static TagBuilder staff(String name, String prefix, String order, GroupType group, ChatColor color, List<String> aliases) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .category(TagCategory.STAFF)
                .order(order)
                .group(group)
                .color(color.name())
                .aliases(aliases)
                .build();
    }

    public static TagBuilder exclusive(String name, String prefix, String order, ChatColor color, List<String> aliases, long createdAt) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .order(order)
                .color(color.name())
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
                .color(color.name())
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
                .color(color.name())
                .group(group)
                .category(TagCategory.VIP)
                .aliases(aliases)
                .createdAt(createdAt)
                .build();
    }

    public static TagBuilder color(String name, String prefix, ChatColor color) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .color(color.name())
                .order("X")
                .category(TagCategory.COLORED)
                .build();
    }

    public static TagBuilder color(String name, String order, String prefix, ChatColor color) {
        return TagBuilder.builder()
                .name(name)
                .prefix(prefix)
                .color(color.name())
                .order(order)
                .category(TagCategory.COLORED)
                .build();
    }

    public ChatColor getColor() {
        return ChatColor.valueOf(this.color);
    }

    public String getId() {
        return getName().toUpperCase();
    }

    public String getColoredName() {
        return getColor() + name;
    }

    public String getPrefix() {
        return Util.color(prefix);
    }

    public PacketBuilder getPacket() {
        return PacketCacheLoader.fromNameOrId(this.packet);
    }

    public boolean hasPacket() {
        return getPacket() != null;
    }

    public boolean isCategory(TagCategory category) {
        return this.category == category;
    }

    public String getByPrefix(TagPrefix prefix) {
        if (this.equals(Tag.DEFAULT.getBuilder())) return getPrefix();

        String prefixRegex = getPrefix().split(" ")[0];

        String result = prefixRegex;

        switch (prefix) {
            case DEFAULT: {
                result = getPrefix();
                break;
            }
            case COLOR: {
                result = getColor().toString();
                break;
            }
            case BRACKETS: {
                String name = isCategory(TagCategory.COLORED)
                        ? ChatColor.stripColor(getPrefix()).split(" ")[0]
                        : getName().toUpperCase();

                result = getColor() + (!name.isBlank() ? "[" + name + "] " : "");
                break;
            }
            case BRACKETS_NORMAL_CASE: {
                String name = isCategory(TagCategory.COLORED)
                        ? ChatColor.stripColor(getPrefix()).split(" ")[0]
                        : getName();

                result = getColor() + (!name.isBlank() ? "[" + name + "] " : "");
                break;
            }
            case DEFAULT_WHITE: {
                result = prefixRegex + " §r";
                break;
            }
            case DEFAULT_GRAY: {
                result = prefixRegex + " §r§7";
                break;
            }
        }

        return result;
    }

    public boolean has(Profile profile) {
        if (profile.hasPermission(getPermission())) return true;

        if (category.equals(TagCategory.COLORED)) return false;

        if (category.equals(TagCategory.EXCLUSIVE)) {
            if (getGroup().equals(GroupType.DEFAULT)) {
                return profile.hasPermission(getPermission());
            } else {
                return profile.hasOnlyGroup(getGroup()) || profile.hasGroup(GroupType.ADMIN);
            }
        }

        if (category.equals(TagCategory.STAFF)) {
            if (!profile.hasGroup(GroupType.ADMIN) && !profile.hasOnlyGroup(getGroup()))
                return false;
        }

        return profile.hasGroup(getGroup());
    }

    public String getPermission() {
        return "tag." + name.toLowerCase();
    }
}
