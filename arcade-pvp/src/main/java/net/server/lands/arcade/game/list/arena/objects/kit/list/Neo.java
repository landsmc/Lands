package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.Arrays;

public class Neo extends Kit {

    public Neo() {
        super("Neo", Item.of(Material.ARROW), KitStyle.STRATEGY, Arrays.asList(
                "§7Seja imune à projeteis", "§7e ninja."
        ));

        setRanks(GroupType.PRO);
        setPrice(30000);
    }
}
