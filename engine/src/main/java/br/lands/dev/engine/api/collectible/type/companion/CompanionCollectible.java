package br.lands.dev.engine.api.collectible.type.companion;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.companion.objects.CompanionAnimation;
import br.lands.dev.engine.api.collectible.type.companion.objects.CompanionFrames;
import br.lands.dev.engine.api.item.Item;
import lombok.Getter;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.List;
import java.util.Map;

@Getter
public abstract class CompanionCollectible extends Collectible {

    protected CompanionFrames frames;

    public CompanionCollectible(String name, CollectibleRarity rarity, List<GroupType> groups, int quality, long releasedAt, String headValue) {
        super(name, CollectibleCategory.COMPANION, rarity, groups, releasedAt);

        this.frames = new CompanionFrames(quality);

        setHeadValue(headValue);

        Engine.getCollectibleController().save(this);
    }

    public Item getIcon() {
        return Item.of(Material.SKULL_ITEM, 3).skullByBase64(getHeadValue());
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
