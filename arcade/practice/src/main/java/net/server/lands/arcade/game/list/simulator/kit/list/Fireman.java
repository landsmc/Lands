package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;

public class Fireman extends Kit {

    public Fireman() {
        super("Fireman", Item.of(Material.LAVA_BUCKET), -1, "§7Não receba dano de fogo.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onFireman(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (isUsing(player) && (event.isCause(EntityDamageEvent.DamageCause.LAVA) || event.getCause().name().startsWith("FIRE")))
            event.setCancelled(true);
    }
}
