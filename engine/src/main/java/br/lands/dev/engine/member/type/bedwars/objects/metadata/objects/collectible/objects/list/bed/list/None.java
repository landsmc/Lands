package br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.list;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.BedDestroyCollectible;
import org.bukkit.Material;

public class None extends BedDestroyCollectible {

    public None() {
        super(null, "Nenhuma", Item.of(Material.BARRIER), System.currentTimeMillis());
    }
}
