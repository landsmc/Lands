package br.lands.dev.engine.api.collectible.type.join.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;

import java.util.ArrayList;

public class RainbowJoin extends JoinCollectible {

    public RainbowJoin() {
        super("Rainbow", CollectibleRarity.EPIC, GroupType.APEX, 1741302134L);
    }

    @Override
    public String[] getMessage(String name) {
        return new String[]{
                "§c§m-§6§m-§e§m-§a§m-§b§m-§c§m-§6§m-§e§m-§a§m-§b§m-§c§m-§6§m-§e§m-§a§m-§b§m-§c§m-§6§m-§e§m-§a§m-§b§m-",
                "",
                name + "§e chegou, chegando!",
                "",
                "§c§m-§6§m-§e§m-§a§m-§b§m-§c§m-§6§m-§e§m-§a§m-§b§m-§c§m-§6§m-§e§m-§a§m-§b§m-§c§m-§6§m-§e§m-§a§m-§b§m-"
        };
    }
}
