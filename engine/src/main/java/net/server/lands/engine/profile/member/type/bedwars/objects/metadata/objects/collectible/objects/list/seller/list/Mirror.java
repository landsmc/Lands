package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;

public class Mirror extends SellerCollectible {

    public Mirror() {
        super(CollectibleRarity.MYTHICAL, "Espelho", Item.of(Material.THIN_GLASS), System.currentTimeMillis());

        setLore("§7As skins serão", "§7uma cópia sua!");
        setRanks(GroupType.LANDS);
    }
}
