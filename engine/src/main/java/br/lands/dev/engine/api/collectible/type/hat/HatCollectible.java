package br.lands.dev.engine.api.collectible.type.hat;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.item.Item;
import lombok.Getter;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@Getter
public class HatCollectible extends Collectible {

    private final String value;

    public HatCollectible(String name, CollectibleRarity rarity, List<GroupType> groups, String value, long releasedAt) {
        super(name, CollectibleCategory.HAT, rarity, groups, releasedAt);

        this.value = value;

        setIcon(Item.of(Material.SKULL_ITEM, 3));
        setHeadValue(value);
    }

    public static void handle() {
        for (HatList hat : HatList.values())
            Engine.getCollectibleController().save(hat.getCosmetic());
    }

    public ItemStack component() {
        return Item.of(Material.SKULL_ITEM, 3, getRarity().getColor() + getName())
                .skullByBase64(value);
    }
}
