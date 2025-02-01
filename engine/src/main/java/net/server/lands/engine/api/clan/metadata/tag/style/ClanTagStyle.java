package net.server.lands.engine.api.clan.metadata.tag.style;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.Arrays;
import java.util.List;

@Getter
@AllArgsConstructor
public enum ClanTagStyle {

    FIXED("Fixo", ChatColor.GREEN, Arrays.asList(
            "As clan tags ficarão fixas,",
            "sendo determinadas com base da cor do clan."
    )),
    DYNAMIC("Dinâmico", ChatColor.GOLD, Arrays.asList(
            "As clan tags ficarão dinâmicas,",
            "ou seja, o membro escolherá a cor que deseja usar."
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
}
