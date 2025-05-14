package net.server.lands.arcade.game.arena.state;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.player.PlayerUtil;
import net.server.lands.engine.bukkit.util.title.TitleAnimation;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.profile.metadata.tag.Tag;
import org.bukkit.Location;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class ArenaStateProvider {

    public static void handle(Arena arena, RoomState state) {

        Arcade arcade = arena.getArcade();

        Set<Player> players = arena.getPlayers();

        switch (state) {
            case WAITING: {

                for (Player player : players) {
                    if (!User.has(player.getUniqueId())) continue;

                    User user = (User) User.of(player.getUniqueId());

                    arcade.handleSidebar(user);
                    arcade.handleHotbar(player, arena);
                }

                break;
            }

            case STARTING: {
                arena.setTime(5);

                for (Player player : players) {
                    if (!User.has(player.getUniqueId())) continue;

                    User user = (User) User.of(player.getUniqueId());

                    if (!user.isPlayer()) continue;

                    TeamPreset team = user.getTeam();

                    if (arcade.hasFlag(ArcadeFlag.WITHOUT_MOVING_STARTING)) {
                        player.clearInventory();

                        Location spawn = user.getTeam().getSpawn();

                        if (spawn != null)
                            player.teleport(spawn);

                        user.setTag(team.getTag());
                    }

                    arcade.handleSidebar(user);
                }
                break;
            }

            case PLAYING: {

                for (Player player : players) {
                    if (!User.has(player.getUniqueId())) return;

                    User user = (User) User.of(player.getUniqueId());

                    if (user.isPlayer()) {
                        PracticeMember member = user.getMember();

                        ArcadeStats stats = member.getStats(arcade.getType());

                        stats.addInt(ArcadeNormalStat.MATCHES, 1);
                        member.updateStats(stats);

                        if (!arcade.hasFlag(ArcadeFlag.WITHOUT_MOVING_STARTING))
                            user.setTag(user.getTeam().getTag());

                        Location spawn = user.getTeam().getSpawn();

                        if (!arcade.hasFlag(ArcadeFlag.NON_TELEPORT_STARTING))
                            player.teleport(spawn);

                        arcade.handleHotbar(player, arena);

                        player.setWalkSpeed(0.2f);

                        arena.hideAndShow(player);
                        arcade.handleSidebar(user);
                    }
                }

                List<Player> playerList = players.stream().filter(player -> {
                    User user = (User) User.of(player.getUniqueId());

                    return user != null && user.isPlayer();
                }).toList();

                PlayerUtil.handleLifeBar(playerList);
                break;
            }

            case RESET: {

                players.forEach(player -> {
                    User user = (User) User.of(player.getUniqueId());

                    if (user == null) {
                        new ProfileCommandProcessMessage(player.getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                        return;
                    }

                    if (user.getMember().getToggle().isAutoMatchEnabled())
                        player.performCommand("playagain");
                    else
                        user.getProfile().redirectToLobby();
                });

                // Gerar uma cópia nova da sala
                Engine.getExecutor().runTask(() -> {
                    if (arena.getPlayers().isEmpty()) {
                        SlimeWorldApi.unloadWorld(arena.getWorld(), () -> {
                            arcade.getArenas().remove(arena);

                            arcade.copyArena(arena);
                        });
                    }
                }, 25L);

                break;
            }

            case ENDING: {
                arena.setTime(10);

                if (arena.hasWinner()) {
                    TeamPreset winner = (TeamPreset) arena.getWinner();

                    if (winner == null) return;

                    List<TeamPreset> losers = Optional.ofNullable(arena.getLosers())
                            .orElse(Collections.emptyList()) // Se for null, retorna lista vazia
                            .stream()
                            .filter(Objects::nonNull) // Remove possíveis valores nulos
                            .map(team -> (TeamPreset) team)
                            .collect(Collectors.toList());

                    // Enviar títulos (Vitória / Derrota)
                    String victoryMessage = winner.getColor()
                                            + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName())
                                            + "§e venceu!";

                    sendEndGameTitles(winner, losers, victoryMessage);

                    // Atualizando estatísticas
                    arcade.handleStatistics(winner, losers);

                    // Criar mensagem de vitória
                    String winnerName = winner.getColor()
                                        + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName());

                    arena.send(winnerName + "§e venceu a partida.");
                } else {
                    Engine.getLogger().severe("[" + arena.id() + "/" + arcade.getType().getName() + "] Nenhum vencedor foi definido na arena.");
                }

                // Ajeitando os jogadores
                for (Player player : players) {
                    User user = (User) User.of(player.getUniqueId());

                    if (user == null) continue;

                    if (user.isPlayer()) {
                        player.clearPotionEffects();

                        user.setTag(Tag.SPECTATOR.getBuilder());
                        arcade.handleHotbar(player, arena);
                    }

                    arena.hideAndShow(player);
                    arcade.handleSidebar(user);

                    player.setHealth(player.getMaxHealth());

                    player.setExp(0);
                    player.setLevel(0);

                    if (arcade.hasFlag(ArcadeFlag.CABIN) && arena.hasWinner()) {
                        Location winnerSpawn = arena.getWinner().getSpawn();

                        if (winnerSpawn != null)
                            player.teleport(winnerSpawn);
                    }

                    BukkitEngine.getManager().getCooldown().resetCooldown(player);

                    PlayerUtil.removeLifeBar(player);
                }
                break;
            }

        }
    }

    private static void sendEndGameTitles(TeamPreset winner, List<TeamPreset> losers, String subTitle) {
        winner.getPlayers().forEach(player -> TitleAnimation.sendWinFrame(player, subTitle));
        losers.forEach(loser -> loser.getPlayers().forEach(player -> TitleAnimation.sendDefeatFrame(player, subTitle)));
    }
}
