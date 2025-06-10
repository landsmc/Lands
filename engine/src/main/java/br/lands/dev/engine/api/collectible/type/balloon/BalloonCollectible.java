package br.lands.dev.engine.api.collectible.type.balloon;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.item.Item;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@Setter
public class BalloonCollectible extends Collectible {

    private List<String> frames;

    private int ticksPerFrame;

    public BalloonCollectible(String name, CollectibleRarity rarity, List<GroupType> groups, long releasedAt) {
        super(name, CollectibleCategory.BALLOON, rarity, groups, releasedAt);

        this.frames = new ArrayList<>();

        Engine.getCollectibleController().save(this);
    }

    public Item getIcon() {
        return Item.of(Material.SKULL_ITEM, 3).skullByBase64(getHeadValue());
    }

    public void setFrames(List<String> frames) {
        this.frames = frames;

        if (getHeadValue() == null)
            setHeadValue(this.frames.get(0));
    }

    public void addFrames(String... frames) {
        this.frames.addAll(Arrays.asList(frames));

        if (getHeadValue() == null)
            setHeadValue(this.frames.get(0));
    }
}
