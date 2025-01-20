package net.minecraft.nord.pylon.profile.metadata.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.enums.TagCategory;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public enum Tag {

    DEFAULT(TagBuilder.builder().name("Membro").prefix("§7").order("Z").color(ChatColor.GRAY).category(TagCategory.NONE).build()),

    /* Staff Tags */
    ADMIN(TagBuilder.staff("Admin", "§4§lADMIN §r§4", "A", GroupType.ADMIN, ChatColor.DARK_RED, new ArrayList<>()));

    private final TagBuilder builder;

    public String getName() {
        return builder.getName();
    }

    public String getId() {
        return builder.getId();
    }

    public GroupType getGroup() {
        return builder.getGroup();
    }

    public String getPrefix() {
        return builder.getPrefix();
    }

    public String getOrder() {
        return builder.getOrder();
    }

    public TagCategory getCategory() {
        return builder.getCategory();
    }

    public String getPermission() {
        return builder.getPermission();
    }

    public ChatColor getColor() {
        return builder.getColor();
    }

    public List<String> getAliases() {
        return builder.getAliases();
    }

    public String getColoredName() {
        return getColor() + getName();
    }

}
