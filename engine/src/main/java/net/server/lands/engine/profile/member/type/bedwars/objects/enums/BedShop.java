package net.server.lands.engine.profile.member.type.bedwars.objects.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum BedShop {

    FAVORITE("Favoritos", Item.of(Material.NETHER_STAR)),
    BLOCKS("Blocos", Item.of(Material.WOOL)),
    COMBAT("Combate", Item.of(Material.STONE_SWORD)),
    ARMOR("Armadura", Item.of(Material.CHAINMAIL_BOOTS)),
    TOOLS("Ferramentas", Item.of(Material.STONE_PICKAXE)),
    ARTILLERY("Artilharia", Item.of(Material.BOW)),
    POTION("Poções", Item.of(Material.BREWING_STAND_ITEM)),
    UTIL("Utilidades", Item.of(Material.TNT));

    private final String name;
    private final ItemStack icon;

    public List<BedWarsItem> items() {
        return Arrays.stream(BedWarsItem.values())
                .filter(item -> item.getShop().equals(this))
                .collect(Collectors.toList());
    }

    public List<BedWarsItem> getItemsList(BedMember member) {
        Predicate<BedWarsItem> predicate = this == FAVORITE
                ? member::isFavoriteItem
                : item -> item.getShop().equals(this);

        return Stream.of(BedWarsItem.values())
                .filter(predicate)
                .collect(Collectors.toList());
    }
}
