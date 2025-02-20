package net.server.lands.engine.api.collectible.type.balloon;

import net.server.lands.engine.Lands;
import net.server.lands.engine.account.context.objects.rank.type.RankType;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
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

        setIcon(Item.of(Material.SKULL_ITEM, 3));

        Engine.getCollectibleController().save(this);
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
