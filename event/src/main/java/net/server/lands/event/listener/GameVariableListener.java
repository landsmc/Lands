package net.server.lands.event.listener;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.bukkit.event.list.player.objects.*;
import net.server.lands.engine.bukkit.event.list.redis.RedisMessageEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.util.Util;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import net.server.lands.event.game.state.GameState;
import net.server.lands.event.user.User;
import net.server.lands.event.variable.Variable;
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

public class GameVariableListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        RedisChannel channel = event.getChannel();

        Game game = Event.getGame();

        switch (channel) {
            case EVENT_OPEN_MESSAGE -> {

                Server server = Engine.getLocalServer();

                server.writeProperty("enabled", true);
            }

            case EVENT_CLOSED_MESSAGE -> game.reset();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamage(PlayerDamageEvent event) {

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

        if (user.isSpectator()) {
            event.setCancelled(true);
            return;
        }

        if (event.died()) {
            event.setCancelled(true);

            user.setState(PlayerState.SPECTATOR);

            game.handleHotbar(player);
            game.hideAndShow(player);

            game.send(user.getProfile().getColoredName() + "§e morreu.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamageTarget(PlayerDamageTargetEvent event) {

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

        if (event.died()) {
            event.setCancelled(true);

            user.setState(PlayerState.SPECTATOR);

            damagerUser.setKills(damagerUser.getKills() + 1);

            game.handleHotbar(target);
            game.hideAndShow(target);

            damager.playSound(Sound.SUCCESSFUL_HIT);

            game.send("%s§r§e morreu para %s§e.".formatted(
                    user.getProfile().getColoredName(),
                    damagerUser.getProfile().getColoredName()
            ));
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {

        Player player = event.getPlayer();

        Game game = Event.getGame();

        if (!game.isState(GameState.PLAYING)) return;

        User user = (User) User.of(player.getUniqueId());

        Block self = player.getLocation().getBlock().getRelative(BlockFace.SELF);

        // Não é espectador, water kill ativado e está na água
        if (!user.isSpectator() && Boolean.TRUE.equals(Variable.WATER_KILL.getValueAs(Boolean.class))
            && self.getType().equals(Material.STATIONARY_WATER)) {

            user.setState(PlayerState.SPECTATOR);

            game.handleHotbar(player);
            game.hideAndShow(player);

            game.send("%s§r§e foi morto pela água.".formatted(user.getProfile().getColoredName()));
        }
    }

    @EventHandler
    public void onPlayerChat(PlayerChatEvent event) {

        Player player = event.getSender();

        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        String message = event.getMessage();

        Game game = Event.getGame();

        if ((Boolean.FALSE.equals(Variable.CHAT.getValueAs(Boolean.class)) || game.isState(GameState.ENDING)) && !profile.isStaffer()) {
            player.sendMessage("§cVocê não pode enviar mensagens neste momento.");
            return;
        }

        Medal medal = profile.getMedal();

        String title = user.isState(PlayerState.SPECTATOR) ? "§7(SPEC) " : "";

        List<Player> playersToSend = Bukkit.getOnlinePlayers()
                .stream()
                .filter(target -> {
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

        playersToSend.forEach(target -> {
            User targetUser = (User) User.of(target.getUniqueId());

            target.sendMessage("%s%s: %s"
                    .formatted(
                            title,
                            (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                            + profile.getTag().getByPrefix(targetUser.getProfile().getTagPrefix()) + profile.getNickname(),
                            profile.isVip() ? "§f" + Util.color(message) : "§7" + message
                    ));
        });
    }


    @EventHandler
    public void onPlayerVanishEnter(PlayerVanishEnterEvent event) {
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
    public void onPlayerVanishQuit(PlayerVanishQuitEvent event) {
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
