package br.lands.dev.event.listener;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.bukkit.service.manager.list.PermissionManager;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.server.Server;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.state.GameState;
import br.lands.dev.event.user.User;
import br.lands.dev.event.game.variable.Variable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class UserListener implements Listener
{

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event)
    {

        Player player = event.getPlayer();

        Account account = Engine.getAccountController().of(player.getUniqueId());

        Server local = Engine.getLocalServer();

        if (local.hasProperty("enabled") && !(boolean) local.readProperty("enabled")) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cO servidor de eventos não está ativo no momento.");
            return;
        }

        if (Boolean.FALSE.equals(Variable.JOIN.getValueAs(Boolean.class)) && !account.isStaffer()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cO evento está disponível somente para membros da equipe.");
            return;
        }

        Game game = Event.getGame();

        if (game.isFull() && !account.isVip()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "§cO evento está cheio!");
            return;
        }

        PlayerState state = game.isState(GameState.PLAYING) ? PlayerState.SPECTATOR : PlayerState.PLAYING;

        new User(player.getUniqueId(), state);
    }

    @EventHandler
    public void onPlayerSpawnLocation(PlayerSpawnLocationEvent event)
    {
        event.setSpawnLocation(Event.getGame().getSpawn());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event)
    {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        Account account = user.getAccount();

        if (account.hasGroup(GroupType.PRIME)) {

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
    public void onPlayerQuit(PlayerQuitEvent event)
    {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user != null) {
            Account account = user.getAccount();
            Game game = Event.getGame();
            if (game != null && user.getState().equals(PlayerState.PLAYING))
                game.send(account.getColoredName() + "§e saiu! (§b" + (game.getOnlineCount() - 1) + "§e/§b" + game.getMaxPlayers() + "§e)");
//            event.setQuitMessage(account.getColoredName() + "§e desistiu do evento.");
        }
    }
}
