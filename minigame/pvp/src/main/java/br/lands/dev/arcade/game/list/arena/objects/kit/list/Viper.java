package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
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

        setRanks(GroupType.APEX);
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
