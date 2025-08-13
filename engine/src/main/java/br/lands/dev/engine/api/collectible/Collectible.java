package br.lands.dev.engine.api.collectible;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.account.metadata.group.type.GroupType;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Collectible {

    private final String name;

    private final CollectibleCategory category;
    private final CollectibleRarity rarity;

    private final GroupType groupToUse;

    private final long releasedAt;

    private List<String> lore = new ArrayList<>();

    private String headValue;
    private Item icon;

    public Collectible(String name, CollectibleCategory category, CollectibleRarity rarity, GroupType groupToUse, long releasedAt) {
        this.name = name;

        this.category = category;
        this.rarity = rarity;

        this.groupToUse = groupToUse;
        this.releasedAt = releasedAt;
    }

    @Override
    public boolean equals(Object collectibleObj) {
        if (collectibleObj == null || getClass() != collectibleObj.getClass()) return false;

        Collectible collectible = (Collectible) collectibleObj;

        return collectible.getName().equalsIgnoreCase(getName()) && collectible.getCategory().equals(getCategory());
    }

    public boolean isFree() {
//        return ranks != null && (ranks.isEmpty() || ranks.stream().allMatch(group -> group.equals(GroupType.DEFAULT)));
        return false;
    }

    public boolean hasAccess(GroupType group) {
        if (group.ordinal() >= GroupType.AURA.ordinal()) return true;

        if (group.equals(GroupType.APEX) || group.equals(GroupType.LANDS)) {
            return category != CollectibleCategory.JOIN && category != CollectibleCategory.TITLE;
        }

        return isFree();
    }

    public String getIdentifier() {
        return category.name().toLowerCase() + ":" + rarity.name().toLowerCase() + ":" + name; // emotion:comum:happy
    }
}
