package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;
import org.bukkit.Material;

public class Random extends SellerCollectible {

    public Random() {
        super(null, "Aleatório", Item.of(Material.NAME_TAG), System.currentTimeMillis());

        setLore("§7Selecione um colecionável", "§7aleatório que você possui.");
    }
}
