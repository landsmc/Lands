package br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;
import org.bukkit.Material;

public class Random extends SellerCollectible {

    public Random() {
        super(null, "Aleatório", Item.of(Material.NAME_TAG), System.currentTimeMillis());

        setLore("§7Selecione um colecionável", "§7aleatório que você possui.");
    }
}
