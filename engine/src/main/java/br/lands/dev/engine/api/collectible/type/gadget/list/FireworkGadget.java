package br.lands.dev.engine.api.collectible.type.gadget.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.gadget.GadgetCollectible;
import br.lands.dev.engine.api.collectible.util.firework.FireworkUtil;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public class FireworkGadget extends GadgetCollectible {

    public FireworkGadget() {
        super("Foguete", CollectibleRarity.EPIC, GroupType.LANDS, 1726529495972L);

        setIcon(Item.of(Material.FIREWORK));
        setLore(Arrays.asList("§7Vá até o céu", "§7com o seu foguete."));
    }

    @Override
    public void handle(Player host) {
        if (hasCooldown(host)) return;

        if (!host.isOnGround()) {
            host.sendMessage("§cVocê precisa estar no chão para usar o Foguete.");
            return;
        }

        Firework firework = host.getWorld().spawn(host.getLocation(), Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();

        meta.setPower(2);
        meta.addEffect(FireworkUtil.getRandomEffect());

        firework.setFireworkMeta(meta);
        firework.setPassenger(host);

        setCooldown(host, TimeUnit.SECONDS.toMillis(15));
    }
}
