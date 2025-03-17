package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;

public class Monk extends Kit {

    public Monk() {
        super("Monk", Item.of(Material.BLAZE_ROD), 12, "§7Bagunçe o inventário dos", "§7seus oponentes.");
    }

    @Override
    public List<Item> getKitItems() {
        return Collections.singletonList(
                Item.of(Material.BLAZE_ROD, "§6Monk")
        );
    }

    @EventHandler
    public void onMonk(PlayerInteractAtEntityEvent event) {
        if (event.getRightClicked() instanceof Player) {
            Player player = event.getPlayer(), clicked = (Player) event.getRightClicked();

            if (hasCooldown(player)) return;

            if (isUsing(player) && isKitItem(player.getItemInHand())) {
                int randomSlot = Engine.getRandom().nextInt(36);

                ItemStack current = (clicked.getItemInHand() != null ? clicked.getItemInHand().clone() : null),
                        random = (clicked.getInventory().getItem(randomSlot) != null ? clicked.getInventory().getItem(randomSlot).clone() : null);

                clicked.getInventory().setItem(randomSlot, current);

                if (random == null) {
                    clicked.setItemInHand(null);
                } else {
                    clicked.getInventory().setItemInHand(random);
                }

                setCooldown(player);

                player.sendMessage("§aO inventário de " + clicked.getName() + " foi bagunçado.");

                clicked.sendMessage("§eO seu inventário foi bagunçado por " + player.getName() + ".");
                clicked.playSound(clicked.getLocation(), Sound.PISTON_RETRACT, 1.5f, 2.0f);
            }
        }
    }
}
