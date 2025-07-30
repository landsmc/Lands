package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.Collections;

public class Fireman extends Kit implements Listener {

    public Fireman() {
        super("Fireman", Item.of(Material.WATER_BUCKET), KitStyle.STRATEGY, Collections.singletonList("§7Seja imune ao fogo!"));

        setRanks(GroupType.APEX);
        setPrice(10000);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFireman(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (isUsingKit(player) && (event.getCause().name().contains("FIRE") || event.getCause().equals(EntityDamageEvent.DamageCause.LAVA)))
            event.setCancelled(true);
    }
}
