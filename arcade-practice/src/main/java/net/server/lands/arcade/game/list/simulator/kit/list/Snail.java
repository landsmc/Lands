package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageTargetEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class Snail extends Kit {

    public Snail() {
        super("Snail", Item.of(Material.SOUL_SAND), -1, "§7Cause lentidão nos", "§7seus oponentes.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {
        Player damager = event.getDamager(), target = event.getTarget();

        if (isUsing(damager) && Engine.getRandom().nextInt(4) == 0) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20 * 3, 0));
        }
    }
}
