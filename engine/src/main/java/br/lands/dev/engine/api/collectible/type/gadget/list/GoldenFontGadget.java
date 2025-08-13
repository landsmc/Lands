package br.lands.dev.engine.api.collectible.type.gadget.list;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.gadget.GadgetCollectible;
import br.lands.dev.engine.api.collectible.util.particle.EnumSound;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class GoldenFontGadget extends GadgetCollectible {

    public GoldenFontGadget() {
        super("Fonte Dourada", CollectibleRarity.COMUM, GroupType.LANDS, 1726599947258L);

        setIcon(Item.of(Material.GOLD_INGOT));
        setLore(Collections.singletonList("§7Dinheiro, Dinheiro, Dinheiro!"));
    }

    @Override
    public void handle(Player host) {
        if (hasCooldown(host)) return;

        new BukkitRunnable() {
            private final List<org.bukkit.entity.Item> items = new ArrayList<>();

            private int time = 20;

            @Override
            public void run() {
                if (time == -30 || !host.isOnline()) {
                    items.forEach(org.bukkit.entity.Item::remove);
                    items.clear();

                    cancel();
                    return;
                }

                if (time > 0) {
                    int r = ThreadLocalRandom.current().nextInt(3);

                    String material = r == 0 ? "GOLD_INGOT" : r == 1 ? "GOLD_BLOCK" : "GOLD_NUGGET";
                    EnumSound.CHICKEN_EGG_POP.play(host.getWorld(), host.getLocation(), 1.0F, 1.0F);

                    org.bukkit.entity.Item item = host.getWorld().dropItem(host.getLocation().clone().add(0.5, 1.7, 0.5), new Item(Material.getMaterial(material)));

                    item.setPickupDelay(999999999);
                    items.add(item);
                }

                --time;
            }
        }.runTaskTimer(Engine.getJavaPlugin(), 0, 2);

        setCooldown(host, TimeUnit.SECONDS.toMillis(30));
    }
}
