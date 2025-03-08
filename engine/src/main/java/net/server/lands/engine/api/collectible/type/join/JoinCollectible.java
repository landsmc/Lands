package net.server.lands.engine.api.collectible.type.join;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.List;

public abstract class JoinCollectible extends Collectible {

    public JoinCollectible(String name, CollectibleRarity rarity, List<GroupType> ranks, long releasedAt) {
        super(name, CollectibleCategory.JOIN, rarity, ranks, releasedAt);

        setIcon(Item.of(Material.NAME_TAG));

        Engine.getCollectibleController().save(this);
    }

    public abstract String[] getMessage(String name);
}
