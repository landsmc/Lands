package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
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

        setRanks(GroupType.APEX);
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
