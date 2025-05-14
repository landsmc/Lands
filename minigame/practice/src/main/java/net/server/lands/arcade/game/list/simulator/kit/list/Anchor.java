package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.util.Vector;

public class Anchor extends Kit {

    public Anchor() {
        super("Anchor", Item.of(Material.ANVIL), -1, "§7Não dê, nem receba", "§7knockback.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {
        Player damager = event.getDamager(), target = event.getTarget();

        if (isUsingNeo(target) || isUsingNeo(damager)) return;

        if (isUsing(damager) || isUsing(target)) {

            sendKnockback(damager);
            sendKnockback(target);
        }
    }

    private void sendKnockback(Player entity) {
        Engine.getExecutor().runTask(() -> {
            entity.setVelocity(new Vector(0, -1, 0));
            entity.playSound(Sound.ANVIL_USE);
        }, 1L);
    }
}
