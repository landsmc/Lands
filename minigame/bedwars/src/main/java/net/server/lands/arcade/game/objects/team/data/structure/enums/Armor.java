package net.server.lands.arcade.game.objects.team.data.structure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public enum Armor {

    NONE("", 0),

    ONE("I", 2),
    TWO("II", 4),
    THREE("III", 8),
    FOUR("IV", 16);

    private final String tag;
    private final int price;

    public String getName() {
        return "Proteção " + tag;
    }

    public boolean isHighest() {
        return this == FOUR;
    }

    public int getAdjustedPrice(Arena arena) {
        if (arena.getSlot().ordinal() < Slot.TRIO.ordinal()) return price;

        return switch (this) {
            case ONE -> 5;
            case TWO -> 10;
            case THREE -> 20;
            case FOUR -> 30;
            default -> price;
        };
    }

    public void applyEnchantment(Player player) {
        BukkitUtil.enchantItemByType(player, BukkitUtil.EquipmentType.ARMOR, Enchantment.PROTECTION_ENVIRONMENTAL, ordinal());
    }
}