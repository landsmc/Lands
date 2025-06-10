package br.lands.dev.hub.listener;

import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

public class CollectibleListener implements Listener {

    @EventHandler
    public void onClickHat(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        boolean blockCollectibleHead = CollectibleOperator.has(player, CollectibleCategory.EMOTION)
                || CollectibleOperator.has(player, CollectibleCategory.HAT)
                || CollectibleOperator.has(player, CollectibleCategory.BANNER);

        Inventory inventory = event.getClickedInventory();

        if (inventory != null && inventory.getType().equals(InventoryType.PLAYER) && event.getSlot() >= 36 && event.getSlot() <= 39 && blockCollectibleHead)
            event.setCancelled(true);
    }
}
