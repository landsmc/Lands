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
    ULTRA("Ultra", ChatColor.LIGHT_PURPLE, new ArrayList<>()),

    /* Special Vip Groups */
    AURA("Aura", ChatColor.DARK_PURPLE, new ArrayList<>()),
    LANDS("Lands", ChatColor.GOLD, new ArrayList<>()),

    /* Special Groups */
    DESIGNER("Designer", ChatColor.DARK_GREEN, new ArrayList<>()),
    CREATOR("Creator", ChatColor.AQUA, new ArrayList<>()),

    /* Staff Groups */
    CREATOR_PLUS("Creator+", ChatColor.DARK_AQUA, new ArrayList<>()),
    BUILDER("Builder", ChatColor.YELLOW, new ArrayList<>()),
    TRIAL("Trial", ChatColor.DARK_PURPLE, new ArrayList<>()),
    MOD("Mod", ChatColor.DARK_PURPLE, new ArrayList<>()),
    MOD_PLUS("Mod+", ChatColor.DARK_PURPLE, new ArrayList<>()),
    ADMIN("Admin", ChatColor.DARK_RED, Collections.singletonList("*"));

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

    public GroupType bellow() {
        return ordinal() > DEFAULT.ordinal() ? values()[ordinal() - 1] : DEFAULT;
    }
}
