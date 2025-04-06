package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.Collections;

public class AntiStomper extends Kit {

    public AntiStomper() {
        super("AntiStomper", Item.of(Material.CHAINMAIL_BOOTS), KitStyle.STRATEGY,
                Collections.singletonList("§7Não seja stompado."));

        setRanks(GroupType.PRO);
        setPrice(15000);
    }
}
