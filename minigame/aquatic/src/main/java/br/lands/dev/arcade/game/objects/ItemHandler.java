package br.lands.dev.arcade.game.objects;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.item.objects.ItemTag;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class ItemHandler {

    private final static List<Item> ITEM_LIST = List.of(
            Item.of(Material.ENDER_PEARL, "§5Pérola do fim").amount(2),
            Item.of(Material.GOLDEN_APPLE, "§5Maça dourada").amount(1),
            Item.of(Material.WOOD_SWORD, "§cEspada flamejante")
                    .enchantment(Enchantment.FIRE_ASPECT, 1)
                    .durability(Material.WOOD_SWORD.getMaxDurability() - 3),
            Item.of(Material.POTION, 8226, "§bAgilidade I (8s)")
                    .tags(new ItemTag("speed_potion", true))
                    .flags(ItemFlag.values()),
            Item.of(Material.POTION, 8201, "§cForça I (15s)")
                    .tags(new ItemTag("strength_potion", true))
                    .flags(ItemFlag.values()),
            Item.of(Material.FIREBALL, "§cBola de fogo").amount(2),
            Item.of(Material.TNT, "§cExplosivo").amount(2),
            Item.of(Material.MAGMA_CREAM, "§eEstilingue"),
            Item.of(Material.SNOW_BALL, "§fBola de neve").amount(3),
            Item.of(Material.STICK, "§5Stick de knockback")
                    .enchantment(Enchantment.KNOCKBACK, 1)
    );

    public static Item random(Item last) {
        Item random = ITEM_LIST.get(Engine.getRandom().nextInt(ITEM_LIST.size()));

        if (last != null) {
            while (random.isSimilar(last))
                random = ITEM_LIST.get(Engine.getRandom().nextInt(ITEM_LIST.size()));
        }

        return random;
    }
}
