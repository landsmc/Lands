package net.server.lands.engine.profile.metadata.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public enum Tag {

    DEFAULT(TagBuilder.builder().name("Membro").prefix("§7").order("Z").color(ChatColor.GRAY).category(TagCategory.NONE).build()),

    /* Vip Tags */
    PRO(TagBuilder.vip("Pro", "§6§lPRO §r§6", "K", GroupType.PRO, ChatColor.GOLD, new ArrayList<>(), -1)),
    LANDS(TagBuilder.vip("Lands", "§6§lLANDS §r§6", "J", GroupType.LANDS, ChatColor.GOLD, new ArrayList<>(), -1)),
    AURA(TagBuilder.vip("Aura", "§5§lAURA §r§5", "I", GroupType.AURA, ChatColor.DARK_PURPLE, new ArrayList<>(), -1)),

    /* Special Tags */
    DESIGNER(TagBuilder.exclusive("Designer", "§2§lDESIGNER §2", "H", GroupType.DESIGNER, ChatColor.DARK_GREEN, new ArrayList<>())),
    CREATOR(TagBuilder.exclusive("Creator", "§b§lCREATOR §r§3", "G", GroupType.CREATOR, ChatColor.AQUA, new ArrayList<>())),

    /* Staff Tags */
    CREATOR_PLUS(TagBuilder.staff("Creator+", "§3§lCREATOR§3+ §3", "F", GroupType.CREATOR_PLUS, ChatColor.DARK_AQUA, new ArrayList<>())),
    BUILDER(TagBuilder.staff("Builder", "§e§lBUILDER §r§e", "E", GroupType.BUILDER, ChatColor.YELLOW, new ArrayList<>())),
    TRIAL(TagBuilder.staff("Trial", "§5§lTRIAL §r§5", "D", GroupType.TRIAL, ChatColor.DARK_PURPLE, new ArrayList<>())),
    MOD(TagBuilder.staff("Mod", "§5§lMOD §r§5", "C", GroupType.MOD, ChatColor.DARK_PURPLE, new ArrayList<>())),
    MOD_PLUS(TagBuilder.staff("Mod+", "§5§lMOD§5+ §r§5", "B", GroupType.MOD_PLUS, ChatColor.DARK_PURPLE, new ArrayList<>())),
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
