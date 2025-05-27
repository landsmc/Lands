package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ItemListener implements Listener {

    @EventHandler
    public void onPotionConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (!Item.exists(event.getItem())) return;

        Item item = Item.convertItem(event.getItem());

        // Poção de Força 1 (15s)
        if (item.hasTag("strength_potion")) {
            event.setCancelled(true);

            player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * 15, 0));

            BukkitUtil.consumeItem(player);
            return;
        }

        // Poção de agilidade I (8s)
        if (item.hasTag("speed_potion")) {
            event.setCancelled(true);

            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 8, 0));

            BukkitUtil.consumeItem(player);
        }

        Item.getItemList().removeIf(stack -> stack.isSimilar(item));
    }
}
