package br.lands.dev.engine.api.collectible.type.join.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;

import java.util.ArrayList;

public class CandyJoin extends JoinCollectible {

    public CandyJoin() {
        super("Candy", CollectibleRarity.EPIC, GroupType.APEX, 1741302134L);
    }

    @Override
    public String[] getMessage(String name) {
        return new String[]{
                "§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-",
                "",
                name + "§e entrou no lobby!",
                "",
                "§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-§d§m-§5§m-"
        };
    }
}
