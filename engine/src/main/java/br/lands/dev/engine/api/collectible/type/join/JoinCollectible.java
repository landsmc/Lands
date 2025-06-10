package br.lands.dev.engine.api.collectible.type.join;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.List;

public abstract class JoinCollectible extends Collectible {

    public JoinCollectible(String name, CollectibleRarity rarity, List<GroupType> ranks, long releasedAt) {
        super(name, CollectibleCategory.JOIN, rarity, ranks, releasedAt);

        setIcon(Item.of(Material.NAME_TAG));

        Engine.getCollectibleController().save(this);
    }

    public abstract String[] getMessage(String name);

    public List<String> toList(String name) {
        return List.of(getMessage(name));
    }
}
