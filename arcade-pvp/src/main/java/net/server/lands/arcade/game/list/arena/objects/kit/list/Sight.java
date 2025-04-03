package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageTargetEvent;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

public class Sight extends Kit implements Listener {

    public Sight() {
        super("Sight", Item.of(Material.INK_SACK, 1), KitStyle.COMBAT,
                Arrays.asList("§7Tenha chance de deixar os",
                        "§7seus inimigos cegos."));
    }

    @EventHandler(ignoreCancelled = true)
    public void onSight(PlayerDamageTargetEvent event) {
        Player target = event.getTarget(), damager = event.getDamager();

        if (isUsingKit(damager) && isAllow(target)) {
            if (isNeo(target)) return;

            if (Engine.getRandom().nextInt(5) == 2) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 0));

                target.getLocation().getWorld().playEffect(target.getLocation().clone().add(0.0, 0.4, 0.0), Effect.CLOUD, 159, 13);
            }
        }
    }
}
