package net.server.lands.engine.profile.member.type.bedwars.objects.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;

import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum BedOre {

    IRON("Ferros", ChatColor.WHITE, Material.IRON_INGOT),
    GOLD("Ouros", ChatColor.GOLD, Material.GOLD_INGOT),
    EMERALD("Esmeraldas", ChatColor.GREEN, Material.EMERALD),
    DIAMOND("Diamantes", ChatColor.AQUA, Material.DIAMOND);

    private final String name;

    private final ChatColor color;
    private final Material material;

    public static BedOre fromMaterial(Material material) {
        return Stream.of(values())
                .filter(ore -> ore.getMaterial().equals(material))
                .findFirst()
                .orElse(null);
    }

    public String getOreName() {
        return name.substring(0, name.length() - 1);
    }

    public String getDisplay() {
        return color + name;
    }

    public String getValue(int price) {
        return color.toString() + price + " " + name;
    }
}
