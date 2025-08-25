package br.lands.dev.event.listener;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.engine.bukkit.event.list.player.objects.*;
import br.lands.dev.engine.bukkit.event.list.redis.RedisMessageEvent;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.state.GameState;
import br.lands.dev.event.user.User;
import br.lands.dev.event.game.variable.Variable;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.List;
import java.util.Objects;

public class VariableListener implements Listener
{

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event)
    {
        RedisChannel channel = event.getChannel();

        Game game = Event.getGame();

        switch (channel) {
            case EVENT_OPEN_MESSAGE -> {

                Server server = Engine.getLocalServer();

                server.writeProperty("enabled", true);
            }

            case EVENT_CLOSED_MESSAGE -> {
                game.getAllUsers().forEach(user -> user.getAccount().redirectToLobby());

                Engine.getExecutor().sync(game::reset, 20 * 2);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamage(PlayerDamageEvent event)
    {

        if (Boolean.FALSE.equals(Variable.DAMAGE_NORMAL.getValueAs(Boolean.class))) {
            event.setCancelled(true);
            return;
        }

        Player player = event.getPlayer();

        Game game = Event.getGame();

        if (!game.isState(GameState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        User user = (User) User.of(player.getUniqueId());
        Account account = user.getAccount();

        if (user.isSpectator()) {
            event.setCancelled(true);
            return;
        }

        if (event.died()) {
            event.setCancelled(true);

            if (!game.isDie())
                user.setState(PlayerState.PLAYING);
            else {
                if (game.isSpec())
                    user.setState(PlayerState.SPECTATOR);
                else {
                    if (account.isStaffer()) {
                        user.setState(PlayerState.VANISH);
                        VanishHandler.handle(player);
                    } else
                        account.redirectTo(ServerType.HUB);
                }
            }

            game.handleHotbar(player);
            game.hideAndShow(player);

            game.send(account.getColoredName() + "§e morreu.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamageTarget(PlayerDamageTargetEvent event)
    {

        if (Boolean.FALSE.equals(Variable.DAMAGE_PLAYER.getValueAs(Boolean.class))) {
            event.setCancelled(true);
            return;
        }

        Game game = Event.getGame();

        if (!game.isState(GameState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        Player target = event.getTarget(), damager = event.getDamager();

        User user = (User) User.of(target.getUniqueId()),
                damagerUser = (User) User.of(damager.getUniqueId());

        if (user.isSpectator() || damagerUser.isSpectator()) {
            event.setCancelled(true);
            return;
        }

        // Se o evento estiver com os times ativados, e os jogadores forem do mesmo time, o dano não é aplicado.
        if (game.isTeam() && user.getEventTeam() != null && damagerUser.getEventTeam() != null
                && user.getEventTeam().getName().equalsIgnoreCase(damagerUser.getEventTeam().getName())) {
            event.setCancelled(true);
            return;
        }

        if (event.died()) {
            event.setCancelled(true);

            if (!game.isDie())
                user.setState(PlayerState.PLAYING);
            else {
                if (game.isSpec())
                    user.setState(PlayerState.SPECTATOR);
                else {
                    if (user.getAccount().isStaffer()) {
                        user.setState(PlayerState.VANISH);
                        VanishHandler.handle(target);
                    } else
                        user.getAccount().redirectTo(ServerType.HUB);
                }
            }

            damagerUser.setKills(damagerUser.getKills() + 1);

            game.handleHotbar(target);
            game.hideAndShow(target);

            damager.playSound(Sound.SUCCESSFUL_HIT);

            game.send("%s§r§e morreu para %s§e.".formatted(
                    user.getAccount().getColoredName(),
                    damagerUser.getAccount().getColoredName()
            ));
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event)
    {

        Player player = event.getPlayer();

        Game game = Event.getGame();

        if (!game.isState(GameState.PLAYING)) return;

        User user = (User) User.of(player.getUniqueId());

        Block self = player.getLocation().getBlock().getRelative(BlockFace.SELF);

        // Não é espectador, water kill ativado e está na água
        if (!user.isSpectator() && Boolean.TRUE.equals(Variable.WATER_KILL.getValueAs(Boolean.class))
                && self.getType().equals(Material.STATIONARY_WATER)) {

            if (!game.isDie())
                user.setState(PlayerState.PLAYING);
            else {
                if (!game.isSpec())
                    if (user.getAccount().isStaffer()) {
                        user.setState(PlayerState.VANISH);
                        VanishHandler.handle(player);
                    } else
                        user.getAccount().redirectTo(ServerType.HUB);
            }

            game.handleHotbar(player);
            game.hideAndShow(player);

            game.send("%s§r§e foi morto pela água.".formatted(user.getAccount().getColoredName()));
        }
    }

    @EventHandler
    public void onPlayerChat(PlayerChatEvent event)
    {

        Player player = event.getSender();

        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        String message = event.getMessage();

        Game game = Event.getGame();

        if ((Boolean.FALSE.equals(Variable.CHAT.getValueAs(Boolean.class)) || game.isState(GameState.ENDING)) && !account.isStaffer()) {
            player.sendMessage("§cVocê não pode enviar mensagens neste momento.");
            return;
        }

        Medal medal = account.getMedal();

        String title = user.isState(PlayerState.SPECTATOR) ? "§7(SPEC) " : "";

        List<Player> playersToSend = Bukkit.getOnlinePlayers()
                .stream()
                .filter(target ->
                {
                    User targetUser = (User) User.of(target.getUniqueId());
                    if (targetUser == null) return false;

                    return switch (user.getState()) {
                        case VANISH, PLAYING -> true;
                        case SPECTATOR -> targetUser.isSpectator();
                        default -> false;
                    };
                })
                .map(OfflinePlayer::getPlayer)
                .filter(Objects::nonNull)
                .toList();

        playersToSend.forEach(target ->
        {
            User targetUser = (User) User.of(target.getUniqueId());

            target.sendMessage("%s%s: %s"
                    .formatted(
                            title,
                            (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                                    + account.getTag().getByPrefix(targetUser.getAccount().getTagPrefix()) + account.getNickname(),
                            account.isVip() ? "§f" + Util.color(message) : "§7" + message
                    ));
        });
    }


    @EventHandler
    public void onPlayerVanishEnter(PlayerVanishEnterEvent event)
    {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user != null) {

            user.setState(PlayerState.VANISH);

            Game game = Event.getGame();

            game.handleHotbar(player);
            game.handleSidebar(user);

            game.hideAndShow(player);
        }
    }

    @EventHandler
    public void onPlayerVanishQuit(PlayerVanishQuitEvent event)
    {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user != null) {

            user.setState(PlayerState.PLAYING);

            Game game = Event.getGame();

            game.handleHotbar(player);
            game.handleSidebar(user);

            game.hideAndShow(player);
        }
    }
}
