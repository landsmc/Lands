package net.server.lands.engine.profile.metadata.group.type;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Getter
@AllArgsConstructor
public enum GroupType {

    DEFAULT("Membro", ChatColor.GRAY, new ArrayList<>()),

    /* Vip Groups */
    PRO("Pro", ChatColor.GOLD, new ArrayList<>()),
    LANDS("Lands", ChatColor.LIGHT_PURPLE, new ArrayList<>()),
    AURA("Aura", ChatColor.DARK_PURPLE, new ArrayList<>()),
    BETA("Beta", ChatColor.DARK_BLUE, new ArrayList<>()),

    /* Special Groups */
    TIKTOK("Tiktok", ChatColor.AQUA, new ArrayList<>()),
    STREAM("Stream", ChatColor.AQUA, new ArrayList<>()),
    YOUTUBER("YouTuber", ChatColor.AQUA, new ArrayList<>()),

    /* Staff Groups */
    HELPER("Helper", ChatColor.BLUE, new ArrayList<>()),
    STUDIO("Studio", ChatColor.DARK_AQUA, new ArrayList<>()),
    BUILDER("Builder", ChatColor.DARK_AQUA, new ArrayList<>()),
    PRIME("Prime", ChatColor.DARK_AQUA, new ArrayList<>()),
    TRIAL("Trial", ChatColor.DARK_PURPLE, new ArrayList<>()),
    MOD("Mod", ChatColor.DARK_PURPLE, new ArrayList<>()),
    MOD_PLUS("Mod+", ChatColor.DARK_PURPLE, new ArrayList<>()),
    ADMIN("Admin", ChatColor.DARK_RED, Collections.singletonList("*")),
    CEO("CEO", ChatColor.DARK_RED, Collections.singletonList("*"));

    private final String name;
    private final ChatColor color;

    private final List<String> permissions;

    public static GroupType fromName(String name) {
        return Arrays.stream(values())
                .filter(group -> group.name().equalsIgnoreCase(name) || group.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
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
