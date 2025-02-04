package net.server.lands.engine.api.clan.metadata.user.role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ClanRole {

    DEFAULT("Membro", ChatColor.GRAY),
    INTEGRATOR("Integrador", ChatColor.BLUE),
    ADMIN("Admin", ChatColor.DARK_RED);

    private final String name;
    private final ChatColor color;

    public static ClanRole fromName(String name) {
        return Arrays.stream(values())
                .filter(role -> role.name().equalsIgnoreCase(name) || role.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public String getColoredName() {
        return color + name;
    }

    public ClanRole next() {
        return this != ADMIN ? ClanRole.values()[ordinal() + 1] : ADMIN;
    }

    public ClanRole previous() {
        return this != DEFAULT ? ClanRole.values()[ordinal() - 1] : DEFAULT;
    }
}
