package net.minecraft.nord.pylon.profile.metadata.group.type;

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

    LEADER("Leader", ChatColor.DARK_RED, Collections.singletonList("*"));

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
}
