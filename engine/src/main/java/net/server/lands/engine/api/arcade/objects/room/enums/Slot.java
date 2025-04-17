package net.server.lands.engine.api.arcade.objects.room.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum Slot {

    NONE("Vazio", "???", 0),
    SOLO("Solo", "1v1", 2),
    DUO("Dupla", "2v2", 4),
    TRIO("Trio", "3v3", 6),
    QUARTET("Quarteto", "4v4", 8);

    private final String name, tag;
    private final int maxPlayers;

    public static Slot fromName(String name) {
        return Arrays.stream(values())
                .filter(slot -> slot.name().equalsIgnoreCase(name) || slot.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public Material getIcon() {
        return switch (this) {
            case NONE, TRIO, QUARTET -> Material.AIR;
            case SOLO -> Material.IRON_SWORD;
            case DUO -> Material.GOLD_SWORD;
        };
    }
}
