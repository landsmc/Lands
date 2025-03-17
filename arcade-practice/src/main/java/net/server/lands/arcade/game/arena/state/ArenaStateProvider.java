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
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.title.TitleAnimation;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.profile.metadata.tag.Tag;
import org.bukkit.Location;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

public class ArenaStateProvider {

    public static void handle(Arena arena, RoomState state) {

        Arcade arcade = arena.getArcade();

        List<Player> players = arena.getPlayers();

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

                    Location spawn = user.getTeam().getBase();

                    if (arcade.hasFlag(ArcadeFlag.WITHOUT_MOVING_STARTING)) {
                        player.clearInventory();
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

                        // Definir time se não tiver
                        if (!user.hasTeam()) {
                            for (TeamPreset team : arena.getTeamsList()) {
                                if (team == null || team.isFull()) continue;

                                user.setTeam(team);
                                break;
                            }
                        }

                        if (!arcade.hasFlag(ArcadeFlag.WITHOUT_MOVING_STARTING))
                            user.setTag(user.getTeam().getTag());

                        Location spawn = user.getTeam().getBase();

                        if (!arcade.hasFlag(ArcadeFlag.NON_TELEPORT_STARTING))
                            player.teleport(spawn);

                        arcade.handleHotbar(player, arena);

                        Engine.getService().runTask(() -> player.setWalkSpeed(0.2f));

                        Engine.getService().runTask(() -> {
                            arena.hideAndShow(user);
                            arcade.handleSidebar(user);
                        }, 2L);
                    }
                }
                break;
            }

            case RESET: {
                players.forEach(player -> {
                    Profile profile = Engine.getProfileController().of(player.getUniqueId());

                    if (profile != null)
                        profile.redirectToLobby();
                });

                // Gerar uma cópia nova da sala
                Engine.getService().runTask(() -> {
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

                    List<TeamPreset> losers = arena.getLosers().stream().map(team -> (TeamPreset) team).collect(Collectors.toList());

                    // Enviar títulos (Vitória / Derrota)
                    sendEndGameTitles(winner, losers, winner.getColor()
                            + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName())
                            + "§e venceu!");

                    // Atualizando estatísticas
                    arcade.handleStatistics(winner, losers);

                    // Criar mensagem de vitória
                    String winnerName = winner.getColor()
                            + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName());

                    arena.send(winnerName + "§e venceu a partida.");
                }

//                /* Visualizar inventário da batalha */
//                if (arena.isSlot(Slot.SOLO) && arena.hasWinner()) {
//                    /* Recolhendo inventários */
//                    players.forEach(player -> {
//                        User user = (User) User.of(player.getUniqueId());
//
//                        if (user != null)
//                            user.setInventoryBase64(Serialization.serializeInventoryOfPlayer(player));
//                    });
//
//                    User winner = (User) User.of(arena.getWinner().getMembers().stream().findFirst().orElse(null)),
//                            loser = (User) User.of(arena.getLoser().getMembers().stream().findFirst().orElse(null));
//
//                    if (winner == null || loser == null) {
//                        Lands.getLogger().log(Level.WARNING, "Não foi possível enviar os inventários de batalha.");
//                    } else {
//                        MenuViewer winnerMenu = new MenuViewer(winner.getAccount().getNickname(), winner.getInventoryBase64(), arena.getModeName(), winner.getAccount().player().getHealth()),
//                                loserMenu = new MenuViewer(loser.getAccount().getNickname(), loser.getInventoryBase64(), arena.getModeName(), loser.getAccount().player().getHealth());
//
//                        TextComponent message = new TextComponent("§aInventários de batalha (Clique para ver) ");
//
//                        TextComponent winnerButton = new TextComponent(arena.getWinner().getColor() + winner.getAccount().getNickname());
//                        winnerButton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mvw " + winnerMenu.getId()));
//
//                        TextComponent loserButton = new TextComponent(arena.getLoser().getColor() + loser.getAccount().getNickname());
//                        loserButton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mvw " + loserMenu.getId()));
//
//                        message.addExtra(winnerButton);
//                        message.addExtra(" §7/ ");
//                        message.addExtra(loserButton);
//
//                        arena.send(message);
//                    }
//                }

                // Ajeitando os jogadores
                players.forEach(player -> {
                    User user = (User) User.of(player.getUniqueId());

                    if (user.isPlayer()) {
                        player.clearPotionEffects();

                        user.setTag(Tag.SPECTATOR.getBuilder());
                        arcade.handleHotbar(player, arena);
                    }

                    arena.hideAndShow(user);
                    arcade.handleSidebar(user);

                    player.setExp(0);
                    player.setLevel(0);

                    if (arcade.hasFlag(ArcadeFlag.CABIN))
                        player.teleport(arena.getWinner().getBase());

                    BukkitEngine.getManager().getCooldown().resetCooldown(player);
                });

                break;
            }
        }
    }

    private static void sendEndGameTitles(TeamPreset winner, List<TeamPreset> losers, String subTitle) {
        winner.getPlayers().forEach(player -> TitleAnimation.sendWinFrame(player, subTitle));
        losers.forEach(loser -> loser.getPlayers().forEach(player -> TitleAnimation.sendDefeatFrame(player, subTitle)));
    }
}
