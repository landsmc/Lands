package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.PvP;
import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Collections;

public class Anchor extends Kit implements Listener {

    public Anchor() {
        super("Anchor", Item.of(Material.ANVIL), KitStyle.COMBAT,
                Collections.singletonList(
                        "§7Não dê, nem receba knockback."
                ));

        setRestrictedKits(Kangaroo.class);

        setRanks(GroupType.APEX);
        setPrice(15000);
    }

    @EventHandler
    public void onAnchor(PlayerDamageTargetEvent event) {
        Player target = event.getTarget(), damager = event.getDamager();

        if ((isUsingKit(target) || isUsingKit(damager)) && !isNeo(target))
            handleVelocity(target);
    }

    protected void handleVelocity(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                player.setVelocity(new Vector(0.0, -1, 0.0));
                player.playSound(player.getLocation(), Sound.ANVIL_USE, 1f, 1f);

                cancel();
            }
        }.runTaskLater(PvP.getInstance(), 1L);
    }
}
