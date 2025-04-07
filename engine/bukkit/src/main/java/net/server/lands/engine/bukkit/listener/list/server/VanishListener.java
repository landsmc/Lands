package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.api.vanish.VanishHandler;
import net.server.lands.engine.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class VanishListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile.isStaffer() && profile.getToggle().isAutoVanishEnabled() && !Engine.isArcadeServer())
            VanishHandler.handle(player);

        // Filtrar admins ativos
        VanishHandler.getVanishList().forEach(target -> {
            Profile vanisher = Engine.getProfileController().of(target.getUniqueId());

            if (vanisher != null && !profile.hasGroup(vanisher.getGroup().getType()))
                target.hidePlayer(player);
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        VanishHandler.remove(event.getPlayer());
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        VanishHandler.remove(event.getPlayer());
    }

    @EventHandler
    public void onClickEntity(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();

        if (event.getRightClicked() instanceof Player && VanishHandler.has(player))
            player.openInventory(((Player) event.getRightClicked()).getInventory());
    }


}
