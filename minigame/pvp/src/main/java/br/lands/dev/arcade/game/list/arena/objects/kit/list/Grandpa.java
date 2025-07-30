package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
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

        setRanks(GroupType.APEX);
        setPrice(15000);
    }
}
