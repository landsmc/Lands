package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.kill;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.BedCollectible;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import org.bukkit.Material;

public class None extends BedCollectible {

    public None() {
        super(BedCollectibleType.FINAL_KILL, null, "Nenhuma", Item.of(Material.BARRIER), System.currentTimeMillis());
    }
}
