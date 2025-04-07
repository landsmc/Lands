package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.item.objects.ItemClick;
import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.service.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.bukkit.service.manager.list.MenuManager;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;

public class MenuListener implements Listener {

    private final MenuManager manager;

    public MenuListener() {
        manager = BukkitEngine.getManager().getMenu();
    }

    // Atualizando os itens dos inventários
    @EventHandler
    public void onInventoryUpdate(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (Map.Entry<UUID, Menu> entry : manager.getCache().entrySet()) {
                Player player = Bukkit.getPlayer(entry.getKey());

                if (player == null) continue;

                Menu menu = entry.getValue();

                if (menu == null || menu.getContents().isEmpty()) continue;

                for (Item item : menu.getContents().values()) {
                    if (item == null || item.getUpdater() == null) continue;

                    item.getUpdater().handle(player.getOpenInventory());
                }
            }
        }
    }

    private void removeMenu(UUID uuid) {
        manager.remove(uuid);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Menu menu = manager.of(event.getPlayer().getUniqueId());

        if (menu != null && !menu.isAllowClose()) {
            menu.show();
            return;
        }

        removeMenu(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        removeMenu(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        removeMenu(event.getPlayer().getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerClickItem(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {

            if (event.getClickedInventory() == null || event.getCurrentItem() == null) {
                event.setCancelled(true);
                return;
            }

            Inventory inventory = event.getClickedInventory();

            if (manager.contains(player.getUniqueId())) {
                if (inventory.equals(player.getInventory())) {
                    event.setCancelled(true);
                    return;
                }

                Menu menu = manager.of(player.getUniqueId());

                ClickType clickType = event.getClick();

                ItemStack currentItem = event.getCurrentItem(), cursor = event.getCursor();

                if ((!menu.isAllowClickItemWithQuantity() && clickType.equals(ClickType.RIGHT) && currentItem.getAmount() > 1)
                        || clickType.equals(ClickType.NUMBER_KEY) || clickType.name().contains("DROP")) {
                    event.setCancelled(true);
                    return;
                }

                if (event.getRawSlot() > inventory.getSize()) {
                    event.setCancelled(false);
                    return;
                }

                if (menu.isProtectedSlot(event.getSlot())) {
                    event.setCancelled(true);
                    return;
                }

                if (clickType.name().startsWith("SHIFT") && !menu.isAllowShift()) {
                    event.setCancelled(true);
                    return;
                }

                if (cursor != null && !cursor.getType().equals(Material.AIR) && (menu.isProtectedSlot(event.getSlot()) || menu.isProtectedContent(currentItem))) {
                    event.setCancelled(true);
                    return;
                }

                Item item = menu.getContents().get(event.getSlot());

                if (item == null)
                    return;

                event.setCancelled(menu.isProtectedContent(event.getCurrentItem()) || !menu.isAllowClick());

                if (!menu.isAllowClick())
                    player.setItemOnCursor(null);

                /* Rodando o clickType */
                ItemClick itemClick = item.getClick();

                if (itemClick != null) itemClick.handle(event);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (!ServerOptions.CAN_DRAG_PLAYER_INVENTORY) {
            event.setCancelled(true);
            return;
        }

        int rawSlotLimit = event.getView().getTopInventory().getSize() + event.getView().getBottomInventory().getSize();

        for (int slot : event.getRawSlots()) {
            if (slot >= rawSlotLimit) {
                event.setCancelled(true);
                return;
            }
        }

        Menu menu = manager.of(player.getUniqueId());

        if (menu != null)
            event.setCancelled(!menu.isAllowDrag());
    }

    @EventHandler
    public void onInteractInventory(InventoryCloseEvent event) {
        InventoryView view = event.getView();

        ItemStack cursor = view.getCursor();

        if (cursor != null)
            view.setCursor(null);
    }

    @EventHandler
    public void onPlayerUseItem(PlayerInteractEvent event) {
        if (event.hasItem()) {
            ItemStack stack = event.getItem();

            if (stack == null || stack.getType().equals(Material.AIR) || !stack.hasItemMeta()) return;
            if (!Item.exists(stack)) return;

            Item item = Item.convertItem(stack);

            if (event.getAction().name().startsWith("RIGHT") && item.getInteract() != null)
                item.getInteract().handle(event);
        }
    }
}