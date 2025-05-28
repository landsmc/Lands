package br.lands.dev.engine.account.metadata.group.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.List;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum GroupType {

    DEFAULT("Membro", ChatColor.GRAY, GroupHierarchy.NONE, List.of()),

    /* Vip Groups */
    PRO("Pro", ChatColor.GOLD, GroupHierarchy.VIP, List.of()),
    LANDS("Lands", ChatColor.LIGHT_PURPLE, GroupHierarchy.VIP, List.of()),
    AURA("Aura", ChatColor.DARK_PURPLE, GroupHierarchy.VIP, List.of()),
    BETA("Beta", ChatColor.DARK_BLUE, GroupHierarchy.VIP, List.of()),

    /* Special Groups */
    TIKTOK("Tiktok", ChatColor.AQUA, GroupHierarchy.EXCLUSIVE, List.of()),
    STREAM("Stream", ChatColor.AQUA, GroupHierarchy.EXCLUSIVE, List.of()),
    YOUTUBER("YouTuber", ChatColor.AQUA, GroupHierarchy.EXCLUSIVE, List.of()),

    /* Staff Groups */
    HELPER("Helper", ChatColor.BLUE, GroupHierarchy.STAFF, List.of()),
    STUDIO("Studio", ChatColor.DARK_AQUA, GroupHierarchy.STAFF, List.of()),
    BUILDER("Builder", ChatColor.DARK_AQUA, GroupHierarchy.STAFF, List.of()),
    PRIME("Prime", ChatColor.DARK_AQUA, GroupHierarchy.STAFF, List.of()),
    TRIAL("Trial", ChatColor.DARK_PURPLE, GroupHierarchy.STAFF, List.of()),
    MOD("Mod", ChatColor.DARK_PURPLE, GroupHierarchy.STAFF, List.of()),
    MOD_PLUS("Mod+", ChatColor.DARK_PURPLE, GroupHierarchy.STAFF, List.of()),
    ADMIN("Admin", ChatColor.DARK_RED, GroupHierarchy.STAFF, List.of("*")),
    CEO("CEO", ChatColor.DARK_RED, GroupHierarchy.STAFF, List.of("*"));

    private final String name;
    private final ChatColor color;

    private final GroupHierarchy hierarchy;
    private final List<String> permissions;

    public static GroupType find(String name) {
        return Stream.of(values())
                .filter(group -> group.name().equalsIgnoreCase(name) || group.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
    
    public boolean isHierarchy(GroupHierarchy hierarchy) {
        return this.hierarchy.equals(hierarchy);
    }

    public String getColoredName() {
        return color + name;
    }

    public String getBoldColorName() {
        return color + ChatColor.BOLD.toString() + name;
    }

    public GroupType bellow() {
        return ordinal() > DEFAULT.ordinal() ? values()[ordinal() - 1] : DEFAULT;
    }
}
