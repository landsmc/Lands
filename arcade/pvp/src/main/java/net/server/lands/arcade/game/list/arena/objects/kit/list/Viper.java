package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageTargetEvent;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;

public class Viper extends Kit implements Listener {

    public Viper() {
        super("Viper", Item.of(Material.SPIDER_EYE), KitStyle.COMBAT,
                Collections.singletonList("§7Envenene os seus inimigos."));

        setRanks(GroupType.PRO);
        setPrice(15000);
    }

    @EventHandler(ignoreCancelled = true)
    public void onViper(PlayerDamageTargetEvent event) {
        Player player = event.getTarget(), damager = event.getDamager();

        if (isUsingKit(damager) && isAllow(player)) {
            if (Engine.getRandom().nextInt(5) == 2) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 80, 0));

                player.getLocation().getWorld().playEffect(player.getLocation().clone().add(0.0, 0.4, 0.0), Effect.STEP_SOUND, 159, 13);
            }
        }
    }
}
