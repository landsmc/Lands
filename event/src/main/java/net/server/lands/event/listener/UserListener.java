package net.server.lands.event.listener;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.bukkit.service.manager.list.PermissionManager;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.server.Server;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import net.server.lands.event.game.state.GameState;
import net.server.lands.event.user.User;
import net.server.lands.event.variable.Variable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class UserListener implements Listener {

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {

        Player player = event.getPlayer();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        Server local = Engine.getLocalServer();

        if (local.hasProperty("enabled") && !(boolean) local.readProperty("enabled")) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cO servidor de eventos não está ativo no momento.");
            return;
        }

        if (Boolean.FALSE.equals(Variable.JOIN.getValueAs(Boolean.class)) && !profile.isStaffer()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cO evento está disponível somente para membros da equipe.");
            return;
        }

        Game game = Event.getGame();

        if (game.isFull() && !profile.isVip()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cO evento está cheio!");
            return;
        }

        PlayerState state = game.isState(GameState.PLAYING) ? PlayerState.SPECTATOR : PlayerState.PLAYING;

        new User(player.getUniqueId(), state);
    }

    @EventHandler
    public void onPlayerSpawnLocation(PlayerSpawnLocationEvent event) {
        event.setSpawnLocation(Event.getGame().getSpawn());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        Profile profile = user.getProfile();

        if (profile.hasGroup(GroupType.PRIME)) {

            // Adicionando permissão especiais

            PermissionManager.addPermissions(player,
                    "worldedit.*",
                    "bukkit.command.gamerule",
                    "bukkit.command.time.add",
                    "bukkit.command.time.set",
                    "bukkit.command.effect");
        }

        user.handle();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user != null) {

            Profile profile = user.getProfile();

            event.setQuitMessage(profile.getColoredName() + "§e desistiu do evento.");
        }
    }
}
