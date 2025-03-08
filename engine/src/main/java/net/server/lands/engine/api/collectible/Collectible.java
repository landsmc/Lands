package net.server.lands.engine.api.collectible;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class Collectible {

    private final String name;

    private final CollectibleCategory category;
    private final CollectibleRarity rarity;

    private final List<GroupType> ranks;

    private final long releasedAt;

    private List<String> lore = new ArrayList<>();

    private String headValue;
    private Item icon;

    public Collectible(String name, CollectibleCategory category, CollectibleRarity rarity, List<GroupType> ranks, long releasedAt) {
        this.name = name;

        this.category = category;
        this.rarity = rarity;

        this.ranks = ranks;
        this.releasedAt = releasedAt;
    }

    @Override
    public boolean equals(Object collectibleObj) {
        if (collectibleObj == null || getClass() != collectibleObj.getClass()) return false;

        Collectible collectible = (Collectible) collectibleObj;

        return collectible.getName().equalsIgnoreCase(getName()) && collectible.getCategory().equals(getCategory());
    }

    public boolean isFree() {
        return ranks != null && (ranks.isEmpty() || ranks.stream().allMatch(group -> group.equals(GroupType.DEFAULT)));
    }

    public boolean hasAccess(GroupType group) {
        return group.ordinal() >= GroupType.ADMIN.ordinal() || isFree() || ranks.stream().anyMatch(type -> group.ordinal() >= type.ordinal());
    }

    public String getIdentifier() {
        return category.name().toLowerCase() + ":" + rarity.name().toLowerCase() + ":" + name; // emotion:comum:happy
    }
}
