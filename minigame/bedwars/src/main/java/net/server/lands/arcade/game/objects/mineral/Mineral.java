package net.server.lands.arcade.game.objects.mineral;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;

@Getter
@AllArgsConstructor
public enum Mineral {

    EMERALD("Esmeralda", ChatColor.GREEN, Material.EMERALD),
    DIAMOND("Diamante", ChatColor.AQUA, Material.DIAMOND),
    GOLD("Ouro", ChatColor.GOLD, Material.GOLD_INGOT),
    IRON("Ferro", ChatColor.GRAY, Material.IRON_INGOT),;

    private final String name;

    private final ChatColor color;
    private final Material material;

    public String getColoredName() {
        return color + name;
    }
}
