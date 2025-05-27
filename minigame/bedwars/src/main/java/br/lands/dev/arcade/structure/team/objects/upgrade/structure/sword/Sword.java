package br.lands.dev.arcade.structure.team.objects.upgrade.structure.sword;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public enum Sword {

    ONE("I", 4),
    TWO("II", 16),
    THREE("III", 32);

    private final String tag;
    private final int price;

    public String getName() {
        return "Afiação " + tag;
    }

    public boolean isHighest() {
        return this == THREE;
    }

    public int getAdjustedPrice(Arena arena) {
        if (arena.getSlot().ordinal() < Slot.TRIO.ordinal()) return price;

        return switch (this) {
            case ONE -> 8;
            case TWO -> 30;
            default -> price;
        };
    }

    public void applyEnchantment(Player player) {
        BukkitUtil.enchantItemByType(player, BukkitUtil.EquipmentType.SWORD, Enchantment.DAMAGE_ALL, ordinal() + 1);
    }
}
