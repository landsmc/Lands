package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageTargetEvent;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;

public class Snail extends Kit implements Listener {

    public Snail() {
        super("Snail", Item.of(Material.SOUL_SAND), KitStyle.COMBAT,
                Collections.singletonList("§7Deixe os seus inimigos lentos."));

        setRanks(GroupType.PRO);
        setPrice(20000);
    }

    @EventHandler
    public void handle(PlayerDamageTargetEvent event) {
        Player player = event.getTarget(), damager = event.getDamager();

        if (isUsingKit(damager) && isAllow(player) && Engine.getRandom().nextInt(4) == 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 3 * 20, 0));
        }
    }
}
