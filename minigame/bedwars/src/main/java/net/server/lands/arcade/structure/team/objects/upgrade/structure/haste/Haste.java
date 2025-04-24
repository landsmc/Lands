package net.server.lands.arcade.structure.team.objects.upgrade.structure.haste;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

@Getter
@AllArgsConstructor
public enum Haste {

    ONE("I", 2),
    TWO("II", 4);

    private final String tag;
    private final int price;

    public String getName() {
        return "Pressa " + tag;
    }

    public boolean isHighest() {
        return this == TWO;
    }

    public int getAdjustedPrice(Arena arena) {
        if (arena.getSlot().ordinal() < Slot.TRIO.ordinal()) return price;

        return switch (this) {
            case ONE -> 4;
            case TWO -> 6;
        };
    }

    public void applyEnchantment(Player player) {

        if (player.hasPotionEffect(PotionEffectType.FAST_DIGGING))
            player.removePotionEffect(PotionEffectType.FAST_DIGGING);

        player.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, Integer.MAX_VALUE, ordinal()));
    }
}
