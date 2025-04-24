package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.list;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.BedDestroyCollectible;
import org.bukkit.Material;

public class None extends BedDestroyCollectible {

    public None() {
        super(null, "Nenhuma", Item.of(Material.BARRIER), System.currentTimeMillis());
    }
}
