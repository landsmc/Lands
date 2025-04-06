package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.Listener;

import java.util.Arrays;

public class Grandpa extends Kit implements Listener {

    public Grandpa() {
        super("Grandpa", Item.of(Material.STICK), KitStyle.COMBAT,
                Arrays.asList("§7Ganhe um graveto com Repulsão II",
                        "§7, e entre os seus inimigos."));

        setSpecialItems(Item.of(Material.STICK, "§aGrandpa").enchantment(Enchantment.KNOCKBACK, 2));

        setRanks(GroupType.PRO);
        setPrice(15000);
    }
}
