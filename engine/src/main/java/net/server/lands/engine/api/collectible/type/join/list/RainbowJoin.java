package net.server.lands.engine.api.collectible.type.join.list;

import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.collectible.type.join.JoinCollectible;

import java.util.ArrayList;

public class RainbowJoin extends JoinCollectible {

    public RainbowJoin() {
        super("Rainbow", CollectibleRarity.EPIC, new ArrayList<>(), 1741302134L);
    }

    @Override
    public String[] getMessage(String name) {
        return new String[]{
                "§a§m-§e§m-§c§m-§f§m-§6§m-§b§m-§d§m-§2§m-§3§m-§5§m-§7§m-",
                "",
                name + "§e chegou, chegando!",
                "",
                "§a§m-§e§m-§c§m-§f§m-§6§m-§b§m-§d§m-§2§m-§3§m-§5§m-§7§m-"
        };
    }
}
