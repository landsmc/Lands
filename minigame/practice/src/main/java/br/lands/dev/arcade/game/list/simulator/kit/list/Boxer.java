package br.lands.dev.arcade.game.list.simulator.kit.list;

import br.lands.dev.arcade.game.list.simulator.kit.Kit;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;

public class Boxer extends Kit {

    public Boxer() {
        super("Boxer", Item.of(Material.QUARTZ), -1, "§7Reduza o dano e fique mais", "§7forte com as mãos.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBoxer(PlayerDamageTargetEvent event) {
        Player damager = event.getDamager(), target = event.getTarget();

        if (isUsing(target) && event.getDamage() > 1.0D)
            event.setDamage(event.getDamage() - 0.25D);

        if (isUsing(damager) && damager.getItemInHand().getType() == Material.AIR) {
            event.setDamage(event.getDamage() + 2.0D);
            return;
        }

        if (isUsing(damager) && damager.getItemInHand().getType() != Material.AIR)
            event.setDamage(event.getDamage() + 0.25D);
    }
}
