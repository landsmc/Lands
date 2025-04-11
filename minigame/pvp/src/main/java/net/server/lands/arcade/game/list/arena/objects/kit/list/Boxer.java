package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerDamageTargetEvent;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Collections;

public class Boxer extends Kit implements Listener {

    public Boxer() {
        super("Boxer", Item.of(Material.QUARTZ), KitStyle.COMBAT,
                Collections.singletonList("§7Receba menos dano."));

        setRanks(GroupType.PRO);
        setPrice(15000);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamagePlayer(PlayerDamageTargetEvent event) {
        Player player = event.getDamager();

        if (isUsingKit(event.getTarget()) && event.getDamage() > 1.0D)
            event.setDamage(event.getDamage() - 0.25D);

        if (isUsingKit(player) && player.getItemInHand().getType() == Material.AIR) {
            event.setDamage(event.getDamage() + 2.0D);
            return;
        }

        if (isUsingKit(player) && player.getItemInHand().getType() != Material.AIR)
            event.setDamage(event.getDamage() + 0.25D);
    }
}
