package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.bukkit.util.translator.ItemTranslator;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class ChestListener implements Listener {

    @EventHandler
    public void onChestInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arena arena = user.getArena();

        Team team = user.getTeam();

        Block clicked = event.getClickedBlock();

        if (event.hasBlock()) {

            if (!user.isPlayer()) {
                event.setCancelled(true);
                return;
            }

            if (clicked == null || !clicked.getType().name().contains("CHEST")) return;

            boolean isEnder = clicked.getType().equals(Material.ENDER_CHEST);

            Team chestTeam = arena.getTeamList()
                    .stream()
                    .filter(search -> search.inIsland(clicked.getLocation()))
                    .findFirst().orElse(null);

            // Tentando colocar 'item'
            if (event.getAction().equals(Action.LEFT_CLICK_BLOCK)) {

                ItemStack hand = player.getItemInHand();

                if (hand == null || hand.getType().equals(Material.AIR)) return;

                if (!isEnder) {

                    Chest chest = (Chest) clicked.getState();

                    if (!team.inIsland(clicked.getLocation())) {

                        if (chestTeam != null && !chestTeam.isDead()) {
                            event.setCancelled(true);

                            player.sendMessage("§cO " + chestTeam.getColor() + "Time " + chestTeam.getName() + "§c ainda está vivo.");
                        } else {
                            depositChest(chest.getInventory(), player);
                        }

                        return;
                    } else
                        depositChest(chest.getInventory(), player);

                } else
                    depositChest(player.getEnderChest(), player);

                return;
            }

            // Tentando abrir
            if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && !isEnder) {
                if (!team.inIsland(clicked.getLocation())) {
                    if (chestTeam != null && !chestTeam.isDead()) {
                        event.setCancelled(true);

                        player.sendMessage("§cO " + chestTeam.getColor() + "Time " + chestTeam.getName() + "§c ainda está vivo.");
                    }
                }
            }

        }
    }

    protected void depositChest(Inventory inventory, Player player) {

        ItemStack hand = player.getItemInHand();

        if (hand == null || hand.getType().equals(Material.AIR)) return;

        BedWarsItem item = BedWarsItem.of(hand);

        boolean forbiddenKeep = (item != null && item.isForbiddenKeep())
                || hand.getType().name().contains("SWORD") || hand.getType().name().contains("AXE") || hand.getType().name().contains("HELMET") || hand.getType().name().contains("CHESTPLATE")
                || hand.getType().name().contains("LEGGINGS") || hand.getType().name().contains("BOOTS")
                || hand.getType().name().contains("PICKAXE") || hand.getType().name().contains("SPADE");

        if (forbiddenKeep) {
            player.sendMessage("§cVocê não pode guardar este item.");
            return;
        }

        if (BukkitUtil.isInventoryFull(inventory)) {
            player.sendMessage("§cO baú está cheio.");
            return;
        }

        inventory.addItem(hand);

        player.setItemInHand(null);

        int amount = hand.getAmount();

        String name = item != null ? item.getName() : ItemTranslator.translate(hand.getType());

        player.sendMessage("§eVocê guardou §6x%s %s§e no baú.".formatted(
                amount,
                name
        ));
    }
}
