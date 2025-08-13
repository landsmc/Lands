package br.lands.dev.engine.api.collectible.type.join.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;

import java.util.ArrayList;

public class AllBlueJoin extends JoinCollectible {

    public AllBlueJoin() {
        super("All Blue", CollectibleRarity.EPIC, GroupType.APEX, 1741302134L);
    }

    @Override
    public String[] getMessage(String name) {
        return new String[]{
                "§b§m-------------------------",
                "",
                name + "§e entrou no lobby!",
                "",
                "§b§m-------------------------"
        };
    }
}
