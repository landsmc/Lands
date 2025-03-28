package net.server.lands.arcade.command;

import net.server.lands.arcade.Practice;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class PlayAgainCommand implements CommandInheritor {

    @Command(name = "playagain", aliases = {"pagain", "pg"})
    public void playAgain(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        Arena currentArena = user.getArena();

        if (currentArena.isState(RoomState.WAITING)) {
            player.sendMessage("§cVocê não pode buscar outras partidas!");
            return;
        }

        Arcade arcade = user.getArcade();

        ArcadeType type = arcade.getType();

        List<UUID> companions = new ArrayList<>();

        if (profile.hasParty()) {
            Party party = profile.getParty();

            // É o líder da party
            if (party.isChief(profile.getId())) {
                companions.addAll(party.getPossibleReserves(type.getSlot()));
            } else {
                player.sendMessage("§cApenas o líder da party pode buscar partidas.");
                return;
            }
        }

        ArcadeRoute route = ArcadeRoute.builder()
                .arcade(type)
                .slot(type.getSlot())
                .state(PlayerState.PLAYING)
                .companions(companions)
                .build();

        List<Arena> arenaList = arcade.getArenas().stream().map(room -> (Arena) room).collect(Collectors.toList());

        Arena arena = arenaList.stream()
                .filter(room -> room.isAvailable() && !room.equals(user.getArena()))
                .findFirst()
                .orElse(null);

        if (arena == null) {
            arena = arcade.createArena(route);

            if (!arena.isLoaded()) {
                Arena finalArena = arena;

                new BukkitRunnable() {

                    @Override
                    public void run() {

                        if (finalArena.isLoaded()) {
                            cancel();

                            user.setRoute(ArcadeRoute.builder()
                                    .arcade(type)
                                    .slot(finalArena.getSlot())
                                    .arenaId(finalArena.id())
                                    .mapId(finalArena.getMap().getId())
                                    .companions(companions)
                                    .state(PlayerState.PLAYING)
                                    .build());

                            finalArena.onEnter(player);
                        }
                    }
                }.runTaskTimer(Practice.getInstance(), 0L, 1L);

                return;
            }
        }

        user.setRoute(ArcadeRoute.builder()
                .arcade(type)
                .slot(arena.getSlot())
                .arenaId(arena.id())
                .mapId(arena.getMap().getId())
                .companions(companions)
                .state(PlayerState.PLAYING)
                .build());

        arena.onEnter(player);
    }
}
