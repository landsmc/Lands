package br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.list;

import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.BedDestroyCollectible;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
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
