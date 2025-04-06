package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.arcade.user.provider.types.simulator.SimulatorUser;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class Ninja extends Kit {

    public Ninja() {
        super("Ninja", Item.of(Material.NETHER_STAR), 5, "§7Agache-se e teleporte-se", "§7até o último oponente.");
    }

    @EventHandler
    public void onShift(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();

        if (isUsing(player)) {
            if (hasCooldown(player)) return;

            SimulatorUser user = (SimulatorUser) SimulatorUser.of(player.getUniqueId());

            if (user != null && user.inCombat()) {
                Player target = user.getCombat().getTarget();

                if (target == null) return;

                if (isUsingNeo(target)) {
                    player.sendMessage("§cVocê não pode usar o Ninja em jogadores com o kit Neo.");
                    return;
                }

                player.teleport(target);

                setCooldown(player);
            }
        }
    }
}
