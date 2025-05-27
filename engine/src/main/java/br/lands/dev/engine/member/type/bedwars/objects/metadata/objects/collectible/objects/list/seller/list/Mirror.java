package br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;

public class Mirror extends SellerCollectible {

    public Mirror() {
        super(CollectibleRarity.MYTHICAL, "Espelho", Item.of(Material.THIN_GLASS), System.currentTimeMillis());

        setLore("§7As skins serão", "§7uma cópia sua!");
        setRanks(GroupType.LANDS);
    }
}
