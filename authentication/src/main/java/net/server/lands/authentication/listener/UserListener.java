package net.server.lands.authentication.listener;

import net.server.lands.authentication.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.bukkit.api.protocol.ProtocolHandler;
import net.server.lands.engine.profile.member.type.auth.AuthMember;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

import java.util.UUID;

public class UserListener implements Listener {

    private final Location spawn;

    public UserListener() {
        this.spawn = new Location(Bukkit.getWorlds().get(0), 0, 50, 0);
    }

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult().equals(AsyncPlayerPreLoginEvent.Result.ALLOWED)) {

            UUID id = event.getUniqueId();

            AuthMember member = Engine.getAuthData().of(id, true);

            if (member == null)
                member = Engine.getAuthData().save(new AuthMember(id));

            Engine.getMemberController().save(member);
            Engine.getAuthData().cancelExpiration(id);

            new User(member);
        }
    }

    @EventHandler
    public void onPlayerSpawn(PlayerSpawnLocationEvent event) {
        event.setSpawnLocation(spawn);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        ProtocolHandler.changePlayerSkin(player, Skin.unknown());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Engine.getAuthData().startExpiration(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        Engine.getAuthData().startExpiration(event.getPlayer().getUniqueId());
    }
}