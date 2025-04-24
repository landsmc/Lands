package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.list;

import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.BedDestroyCollectible;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Location;
import org.bukkit.Material;

public class Rocket extends BedDestroyCollectible {

    public Rocket() {
        super(CollectibleRarity.RARE, "Foguetinho", Item.of(Material.FIREWORK), 1729792699944L);

        setLore("§7Solte um foguetão!");
        setRanks(GroupType.LANDS);
    }

    @Override
    public void execute(Location location) {
        location = location.clone().add(0.5, 0.5, 0.5);

        for (int i = 0; i < 5; i++)
            BukkitUtil.launchFirework(location);
    }
}
