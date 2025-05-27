package br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.kill;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.BedCollectible;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import org.bukkit.Material;

public class None extends BedCollectible {

    public None() {
        super(BedCollectibleType.FINAL_KILL, null, "Nenhuma", Item.of(Material.BARRIER), System.currentTimeMillis());
    }
}
