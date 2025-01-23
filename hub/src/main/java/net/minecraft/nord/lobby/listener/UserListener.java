package net.minecraft.nord.lobby.listener;

import net.minecraft.nord.lobby.Hub;
import net.minecraft.nord.lobby.user.User;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.profile.Profile;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class UserListener implements Listener {

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!event.getLoginResult().equals(AsyncPlayerPreLoginEvent.Result.ALLOWED)) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        new User(event.getUniqueId());
    }

    @EventHandler
    public void onPlayerSpawnLocation(PlayerSpawnLocationEvent event) {
        Player player = event.getPlayer();

        Profile profile = Pylon.getProfileController().of(player.getUniqueId());

        Location spawn = Hub.getLoader().getArchitect().getLocation("spawn");

        if (spawn != null && profile.isVip())
            spawn = spawn.clone().add(0, 3.5, 0);

        event.setSpawnLocation(spawn != null ? spawn : player.getWorld().getSpawnLocation());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        user.handle();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Hub.getLoader().getArchitect().quit(event.getPlayer());
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        Hub.getLoader().getArchitect().quit(event.getPlayer());
    }
}
