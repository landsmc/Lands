package br.lands.dev.engine.bukkit.listener.list.server;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class VanishListener implements Listener {

//    @EventHandler(priority = EventPriority.MONITOR)
//    public void onPlayerJoin(PlayerJoinEvent event) {
//        Player player = event.getPlayer();
//
//        Account account = Engine.getAccountController().of(player.getUniqueId());
//
//        if (account.isStaffer() && account.getToggle().isAutoVanishEnabled() && !Engine.isArcadeServer())
//            VanishHandler.handle(player);
//
//        // Filtrar admins ativos
//        VanishHandler.getVanishList().forEach(target -> {
//            Account vanisher = Engine.getAccountController().of(target.getUniqueId());
//
//            if (vanisher != null && !account.hasGroup(vanisher.getGroup().getType()))
//                target.hidePlayer(player);
//        });
//    }
//
//    @EventHandler
//    public void onPlayerQuit(PlayerQuitEvent event) {
//        VanishHandler.remove(event.getPlayer());
//    }
//
//    @EventHandler
//    public void onPlayerKick(PlayerKickEvent event) {
//        VanishHandler.remove(event.getPlayer());
//    }
//
//    @EventHandler
//    public void onClickEntity(PlayerInteractAtEntityEvent event) {
//        Player player = event.getPlayer();
//
//        if (event.getRightClicked() instanceof Player && VanishHandler.has(player))
//            player.openInventory(((Player) event.getRightClicked()).getInventory());
//    }


}
