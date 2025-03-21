package net.server.lands.arcade.game.list.uhc;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.serialization.Serialization;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

@IgnoreEvent
public class UHC extends Arcade {

    public UHC(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_UHC_1V1, mapSource, minRooms, maxRooms);
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        User user = (User) User.of(player.getUniqueId());

        if (arena.isReady(player)) {
            String base64 = user.getMember().getArcadeMenuBase64(getType());

            if (base64 != null)
                Serialization.sendInventoryToPlayerFromBase64(player, base64);

            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.DIAMOND, Enchantment.PROTECTION_ENVIRONMENTAL);

        } else
            handleDefaultHotbar(player);
    }

    @EventHandler
    public void onAppleCurator(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {
            ItemStack item = player.getItemInHand();

            if (item == null || item.getType() == Material.AIR || !item.hasItemMeta() || item.getItemMeta().getDisplayName() == null)
                return;

            if (item.getItemMeta().getDisplayName().equalsIgnoreCase("§6Maça Curadora")) {
                player.addPotionEffects(
                        new PotionEffect(PotionEffectType.SPEED, 20 * 10, 0),
                        new PotionEffect(PotionEffectType.ABSORPTION, 20 * 120, 0),
                        new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 2)
                );

                BukkitUtil.consumeItem(player);
            }
        }
    }

}
