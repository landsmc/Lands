package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.kill;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.BedCollectible;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import org.bukkit.Material;

public class Random extends BedCollectible {

    public Random() {
        super(BedCollectibleType.FINAL_KILL, null, "Aleatório", Item.of(Material.NAME_TAG), System.currentTimeMillis());

        setLore("§7Selecione um colecionável", "§7aleatório que você possui.");
    }
}
