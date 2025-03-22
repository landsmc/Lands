package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import java.util.Collections;

public class Fisherman extends Kit implements Listener {

    public Fisherman() {
        super("Fisherman", Item.of(Material.FISHING_ROD), KitStyle.STRATEGY,
                Collections.singletonList("§7Fisgue os seus inimigos."));

        setSpecialItems(Item.of(Material.FISHING_ROD, "§aFisherman").unbreakable());

        setRanks(GroupType.PRO);
        setPrice(20000);
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        Player player = event.getPlayer();

        Entity caught = event.getCaught();

        if (isUsingKit(player) && caught instanceof Player) {
            player.getItemInHand().setDurability((short) 0);

            if (event.getState() == PlayerFishEvent.State.CAUGHT_ENTITY) {
                if (isNeo((Player) caught))
                    return;

                caught.teleport(player.getLocation());
            }
        }
    }
}
