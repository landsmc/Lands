package br.lands.dev.hub.listener;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import br.lands.dev.engine.bukkit.util.translator.ItemTranslator;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.host.Host;
import br.lands.dev.hub.user.User;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChestListener {

    private final Architect architect = Hub.getLoader().getArchitect();

    private final Map<UUID, HologramClient> holoMap = new HashMap<>();
    private final Map<UUID, BukkitTask> pending = new HashMap<>();   // debounce

    @EventHandler
    public void onHeld(PlayerItemHeldEvent e) {

        Player p = e.getPlayer();
        User user = (User) User.of(p.getUniqueId());
        if (user == null) return;

        Host host = user.getHost();
        if (host == null) return;

        /* cancela a task pendente (se o jogador trocar de slot de novo antes do delay) */
        BukkitTask old = pending.remove(p.getUniqueId());
        if (old != null) old.cancel();

        /* agenda uma verificação daqui a 2 ticks (~100 ms) */
        BukkitTask task = Bukkit.getScheduler().runTaskLater(Hub.getInstance(), () -> {

            Location chestLoc = architect.getLocation(host.getWorld(), "chest_block");
            if (chestLoc == null || chestLoc.getBlock().getType() != Material.CHEST) {
                removeHolo(p); return;
            }

            chestLoc = chestLoc.clone().add(0.5, -1, 0.5);

            ItemStack stack = p.getInventory().getItem(e.getNewSlot());
            boolean show = stack != null && !stack.getType().equals(Material.AIR)
                    && p.getLocation().distanceSquared(chestLoc) <= 400;

            if (!show) { removeHolo(p); return; }

            HologramClient hc = holoMap.get(p.getUniqueId());
            if (hc == null) {
                /* garante que não existe resíduo na engine */
                BukkitEngine.getManager().getHologram().removeClient(p, "chest_hologram");
                hc = BukkitEngine.getManager()
                        .getHologram()
                        .spawnClient(p, "chest_hologram", chestLoc);
                holoMap.put(p.getUniqueId(), hc);
            }
            hc.setText(List.of("§eBate no baú", "§epara depositar."));
        }, 12L);  // 2 ticks

        pending.put(p.getUniqueId(), task);
    }

    private void removeHolo(Player p) {
        HologramClient hc = holoMap.remove(p.getUniqueId());
        if (hc != null) hc.destroy();
        BukkitEngine.getManager().getHologram().removeClient(p, "chest_hologram");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {   // limpeza
        BukkitTask t = pending.remove(e.getPlayer().getUniqueId());
        if (t != null) t.cancel();
        removeHolo(e.getPlayer());
    }

    @EventHandler
    public void onChestDetection(PlayerInteractEvent event) {

        Player player = event.getPlayer();
        User user = (User) User.of(player.getUniqueId());
        if (user == null) return;

        Host host = user.getHost();
        if (host == null) return;

        if (event.hasBlock() && event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {

            ItemStack hand = player.getItemInHand();

            if (hand == null || hand.getType().equals(Material.AIR)) return;

            Block clicked = event.getClickedBlock();

            if (clicked.isEmpty() || !clicked.getType().equals(Material.CHEST)) return;

            Location chestLocation = architect.getLocation(host.getWorld(), "chest_block");

            if (chestLocation == null || !chestLocation.getBlock().getType().equals(Material.CHEST)) return;

            if (chestLocation.distance(clicked.getLocation()) <= 0.5) {

                Chest chest = (Chest) clicked.getState();

                Inventory inventory = chest.getInventory();

                if (BukkitUtil.isInventoryFull(inventory)) {
                    player.sendMessage("§cO baú está cheio.");
                    return;
                }

                inventory.addItem(hand);

                player.sendMessage("§aVocê guardou o item " + ItemTranslator.translate(hand.getType()) + " no baú.");

                player.setItemInHand(null);

                Engine.getExecutor().sync(() -> removeHolo(player), 5);

                player.updateInventory();
            }
        }
    }
}
