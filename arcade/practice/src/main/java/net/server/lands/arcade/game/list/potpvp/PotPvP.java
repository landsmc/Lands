package net.server.lands.arcade.game.list.potpvp;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerCooldownEndEvent;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.PlayerInventory;

@IgnoreEvent
public class PotPvP extends Arcade {

    private static final String ENDER_PEARL_KEY = "Pérola do Fim";
    private static final int ENDER_COOLDOWN = 15; // 15 segundos

    public PotPvP(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_POT_PVP_1V1, mapSource, minRooms, maxRooms);
    }

    @EventHandler
    public void onUseEnder(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();

        if (projectile instanceof EnderPearl && projectile.getShooter() instanceof Player) {
            Player shooter = (Player) projectile.getShooter();

            if (isAllowedToReceive(shooter)) {

                if (hasCooldown(shooter, ENDER_PEARL_KEY)) {
                    event.setCancelled(true);
                    return;
                }

                setCooldown(shooter, ENDER_PEARL_KEY, ENDER_COOLDOWN);
            }
        }
    }

    @EventHandler
    public void onEnderCooldownEnd(PlayerCooldownEndEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player) && event.getCooldown().getName().equalsIgnoreCase(ENDER_PEARL_KEY)) {
            player.playSound(Sound.LEVEL_UP);

            player.sendMessage("§aAgora você pode usar a '" + ENDER_PEARL_KEY + "'.");
        }
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            PlayerInventory inv = player.getInventory();

            inv.clear();

            for (int i = 0; i < 36; i++)
                inv.setItem(i, Item.of(Material.POTION, 16453));

            inv.setItem(0, Item.of(Material.DIAMOND_SWORD)
                    .enchantment(Enchantment.DAMAGE_ALL, 1)
                    .unbreakable());

            inv.setItem(1, Item.of(Material.ENDER_PEARL).amount(16));
            inv.setItem(2, Item.of(Material.POTION, 8226));
            inv.setItem(3, Item.of(Material.POTION, 8201));

            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.DIAMOND);

            player.updateInventory();
        } else
            handleDefaultHotbar(player);
    }
}
