package br.lands.dev.engine.api.collectible.type.join.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;

import java.util.ArrayList;

public class DefaultJoin extends JoinCollectible {

    public DefaultJoin() {
        super("Padrão", CollectibleRarity.COMUM, GroupType.APEX, 1741302134L);

        setIcon(Item.of(Material.BARRIER));
    }

    @Override
    public String[] getMessage(String name) {
        return new String[]{
                name + "§e entrou no lobby!"
        };
    }
}
