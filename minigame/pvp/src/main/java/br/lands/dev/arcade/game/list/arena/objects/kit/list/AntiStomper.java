package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.Collections;

public class AntiStomper extends Kit {

    public AntiStomper() {
        super("AntiStomper", Item.of(Material.CHAINMAIL_BOOTS), KitStyle.STRATEGY,
                Collections.singletonList("§7Não seja stompado."));

        setRanks(GroupType.APEX);
        setPrice(15000);
    }
}
