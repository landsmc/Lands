package net.server.lands.engine.api.collectible.type.companion;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.collectible.type.companion.objects.CompanionAnimation;
import net.server.lands.engine.api.collectible.type.companion.objects.CompanionFrames;
import net.server.lands.engine.api.item.Item;
import lombok.Getter;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.List;
import java.util.Map;

@Getter
public abstract class CompanionCollectible extends Collectible {

    protected CompanionFrames frames;

    public CompanionCollectible(String name, CollectibleRarity rarity, List<GroupType> groups, int quality, long releasedAt, String headValue) {
        super(name, CollectibleCategory.COMPANION, rarity, groups, releasedAt);

        this.frames = new CompanionFrames(quality);

        setIcon(Item.of(Material.SKULL_ITEM, 3));
        setHeadValue(headValue);

        Engine.getCollectibleController().save(this);
    }

    public Map<Integer, List<CompanionAnimation>> getFrames() {
        return this.frames.getFrames();
    }

    public Map<Integer, List<CompanionAnimation>> getIdleFrames() {
        return this.frames.getIdleFrames();
    }

    public Map<Integer, List<CompanionAnimation>> getKeyFrames() {
        return this.frames.getKeyFrames();
    }

    public Map<Integer, List<CompanionAnimation>> getIdleKeyFrames() {
        return this.frames.getIdleKeyFrames();
    }

    public boolean hasIdleAnimation() {
        return !this.frames.getIdleFrames().isEmpty();
    }
}
