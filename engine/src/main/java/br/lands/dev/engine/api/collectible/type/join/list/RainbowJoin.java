package br.lands.dev.engine.api.collectible.type.join.list;

import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;

import java.util.ArrayList;

public class RainbowJoin extends JoinCollectible {

    public RainbowJoin() {
        super("Rainbow", CollectibleRarity.EPIC, new ArrayList<>(), 1741302134L);
    }

    @Override
    public String[] getMessage(String name) {
        return new String[]{
                "§a-§e-§c-§f-§6-§b-§d-§2-§3-§5-§7-",
                "",
                name + "§e chegou, chegando!",
                "",
                "§a-§e-§c-§f-§6-§b-§d-§2-§3-§5-§7-"
        };
    }
}
