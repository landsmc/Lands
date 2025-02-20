package net.server.lands.engine.api.collectible.type.emotion;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@Setter
public class EmotionCollectible extends Collectible {

    private List<String> frames;

    private final int ticksPerFrame;

    public EmotionCollectible(String name, CollectibleRarity rarity, List<GroupType> groups, int ticksPerFrame, long releasedAt) {
        super(name, CollectibleCategory.EMOTION, rarity, groups, releasedAt);

        this.frames = new ArrayList<>();
        this.ticksPerFrame = ticksPerFrame;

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

    @Getter
    @RequiredArgsConstructor
    public static class EmotionAnimation {

        private final EmotionCollectible cosmetic;

        private int ticks, intervalTick, currentFrame;
        private boolean up;

        public String next() {
            String next = null;

            if (this.ticks < cosmetic.getTicksPerFrame()) {
                this.ticks++;
            } else {
                this.ticks = 0;
                next = cosmetic.getFrames().get(currentFrame);

                if (this.up) {
                    if (this.currentFrame >= cosmetic.getFrames().size() - 1) {
                        this.up = false;
                    } else {
                        this.currentFrame++;
                    }
                } else {
                    if (this.currentFrame == 0) {
                        if (this.intervalTick >= 20 / this.cosmetic.getTicksPerFrame()) {
                            this.up = true;
                            this.intervalTick = 0;
                        } else {
                            this.intervalTick++;
                        }
                    } else {
                        this.currentFrame--;
                    }
                }
            }

            return next;
        }
    }
}
