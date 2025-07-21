package br.lands.dev.engine.account.metadata.group.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.List;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum GroupType {

    DEFAULT("Membro", "", ChatColor.GRAY, GroupHierarchy.NONE, List.of()),

    /* Vip Groups */
    PRO("Pro", null, ChatColor.GOLD, GroupHierarchy.VIP, List.of()),
    LANDS("Lands", "1181029824341479535", ChatColor.LIGHT_PURPLE, GroupHierarchy.VIP, List.of()),
    AURA("Aura", "1354172943281815792", ChatColor.DARK_PURPLE, GroupHierarchy.VIP, List.of()),
    BETA("Beta", "1161883104449933374", ChatColor.DARK_BLUE, GroupHierarchy.VIP, List.of()),

    /* Special Groups */
    TIKTOK("Tiktok", "1366832528849244191", ChatColor.AQUA, GroupHierarchy.EXCLUSIVE, List.of()),
    STREAM("Stream", "1366832415062097971", ChatColor.AQUA, GroupHierarchy.EXCLUSIVE, List.of()),
    YOUTUBER("YouTuber", "1366833079150317578", ChatColor.AQUA, GroupHierarchy.EXCLUSIVE, List.of()),

    /* Staff Groups */
    HELPER("Helper", "1322004425929265182", ChatColor.BLUE, GroupHierarchy.STAFF, List.of()),
    STUDIO("Studio", "1176269751606059149", ChatColor.DARK_AQUA, GroupHierarchy.STAFF, List.of()),
    BUILDER("Builder", "1161862679992991756", ChatColor.DARK_AQUA, GroupHierarchy.STAFF, List.of()),
    PRIME("Prime", "1164645924748939344", ChatColor.DARK_AQUA, GroupHierarchy.STAFF, List.of()),
    TRIAL("Trial", "1161863455838568449", ChatColor.DARK_PURPLE, GroupHierarchy.STAFF, List.of()),
    MOD("Mod", "1161863084332298260", ChatColor.DARK_PURPLE, GroupHierarchy.STAFF, List.of()),
    MOD_PLUS("Mod+", "1161863251882156084", ChatColor.DARK_PURPLE, GroupHierarchy.STAFF, List.of()),
    ADMIN("Admin", "1070462674523127908", ChatColor.DARK_RED, GroupHierarchy.STAFF, List.of("*")),
    CEO("CEO", "1290409621626032179", ChatColor.DARK_RED, GroupHierarchy.STAFF, List.of("*"));

    private final String name;
    private final String discordId;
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
