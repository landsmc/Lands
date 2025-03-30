package net.server.lands.arcade.game.objects;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.item.objects.ItemTag;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class ItemHandler {

    private final static List<Item> ITEM_LIST = ImmutableList.of(
            Item.of(Material.ENDER_PEARL, "§5Pérola do fim").amount(2),
            Item.of(Material.GOLDEN_APPLE, "§5Maça dourada").amount(1),
            Item.of(Material.WOOD_SWORD, "§cEspada flamejante")
                    .enchantment(Enchantment.FIRE_ASPECT, 1)
                    .durability(Material.WOOD_SWORD.getMaxDurability() - 3),
            Item.of(Material.POTION, 8226, "§bAgilidade I (8s)")
                    .tags(new ItemTag("speed_potion", true))
                    .flags(ItemFlag.values()),
            Item.of(Material.POTION, 8201, "§cForça I")
                    .tags(new ItemTag("strength_potion", true))
                    .flags(ItemFlag.values())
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
