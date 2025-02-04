package net.server.lands.engine.api.clan.metadata.tag.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.Arrays;
import java.util.List;

@Getter
@AllArgsConstructor
public enum ClanTagStyle {

    FIXED("Fixo", ChatColor.GREEN, Arrays.asList(
            "§7As clã tags ficarão fixas,",
            "§7determinadas com a tag do clã."
    )),
    DYNAMIC("Dinâmico", ChatColor.GOLD, Arrays.asList(
            "§7As clã tags ficarão dinâmicas,",
            "§7ou seja, o membro escolherá a tag que deseja usar."
    ));

    private final String name;
    private final ChatColor color;

    private final List<String> lore;

    public static ClanTagStyle fromName(String name) {
        return Arrays.stream(values())
                .filter(style -> style.name().equalsIgnoreCase(name) || style.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public ClanTagStyle next() {
        return this == FIXED ? DYNAMIC : FIXED;
    }
}
