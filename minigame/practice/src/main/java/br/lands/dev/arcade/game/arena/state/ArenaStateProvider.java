package br.lands.dev.arcade.game.arena.state;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.api.arcade.slime.SlimeWorldApi;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.util.player.PlayerUtil;
import br.lands.dev.engine.bukkit.util.title.animation.TitleAnimation;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import br.lands.dev.engine.member.type.practice.PracticeMember;
import br.lands.dev.engine.account.metadata.tag.Tag;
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
                        new AccountCommandProcessMessage(player.getUniqueId(), "lobby", AccountCommandProcessMessage.CommandServerType.PROXY).submit();
                        return;
                    }

                    if (user.getMember().getToggle().isAutoMatchEnabled())
                        player.performCommand("playagain");
                    else
                        user.getAccount().redirectToLobby();
                });

                // Gerar uma cópia nova da sala
                Engine.getExecutor().sync(() -> {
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
