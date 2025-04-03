package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.Collections;

public class Fireman extends Kit implements Listener {

    public Fireman() {
        super("Fireman", Item.of(Material.WATER_BUCKET), KitStyle.STRATEGY, Collections.singletonList("§7Seja imune ao fogo!"));

        setRanks(GroupType.PRO);
        setPrice(10000);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFireman(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (isUsingKit(player) && (event.getCause().name().contains("FIRE") || event.getCause().equals(EntityDamageEvent.DamageCause.LAVA)))
            event.setCancelled(true);
    }
}
