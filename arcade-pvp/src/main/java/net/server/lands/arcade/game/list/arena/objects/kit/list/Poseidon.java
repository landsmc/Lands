package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;

public class Poseidon extends Kit implements Listener {

    public Poseidon() {
        super("Poseidon", Item.of(Material.WATER_BUCKET), KitStyle.COMBAT,
                Collections.singletonList(
                        "§7Fique mais forte ao entrar na água."
                ));

        setRanks(GroupType.PRO);
        setPrice(10000);
    }

    @EventHandler
    public void handle(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        Material self = event.getTo().getBlock().getRelative(BlockFace.SELF).getType();

        if (isUsingKit(player)) {
            if (self.name().contains("WATER"))
                player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, Integer.MAX_VALUE, 0));
            else if (player.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE))
                player.removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
        }
    }
}
