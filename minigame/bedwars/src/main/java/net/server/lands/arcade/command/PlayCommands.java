package net.server.lands.arcade.command;

import net.server.lands.arcade.BedWars;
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
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayCommands implements CommandInheritor {

    @Command(name = "start", group = GroupType.MOD_PLUS)
    public void start(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        if (arena.isState(RoomState.PLAYING)) {
            player.sendMessage("§cA partida já iniciou!");
            return;
        }

        arena.setState(RoomState.PLAYING);
    }

    @Command(name = "playagain")
    public void playAgain(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        Arcade arcade = user.getArcade();

        Arena currentArena = user.getArena();

        if (currentArena.isState(RoomState.WAITING)) {
            player.sendMessage("§cVocê não pode buscar outras partidas!");
            return;
        }

        ArcadeType type = arcade.getType();

        List<UUID> companions = new ArrayList<>();

        if (profile.hasParty()) {
            Party party = profile.getParty();

            if (!party.isChief(player.getUniqueId())) {
                player.sendMessage("§cApenas o líder da party pode buscar partidas.");
                return;
            }

            // É o líder da party
            companions.addAll(party.getPossibleReserves(currentArena));

            companions.forEach(id -> {
                User company = (User) User.of(id);

                if (company != null)
                    company.setOnlyState(PlayerState.PLAYING);
            });
        }

        ArcadeRoute route = ArcadeRoute.builder()
                .arcade(type)
                .slot(type.getSlot())
                .type(currentArena.getType())
                .state(PlayerState.PLAYING)
                .companions(companions)
                .build();

        List<Arena> arenaList = arcade.getArenas()
                .stream()
                .map(room -> (Arena) room)
                .toList();

        // Filtrando por:
        // - Arena disponível
        // - Arena não é a mesma que a atual
        // - O tipo (CASUAL, RANKED) é o mesmo que dá arena atual

        Arena arena = arenaList.stream()
                .filter(room -> room.isAvailable()
                                && !room.equals(currentArena)
                                && room.getType().equals(currentArena.getType()))
                .findFirst()
                .orElse(null);

        if (arena != null) {
            user.setOnlyState(PlayerState.PLAYING);

            user.setRoute(transformRouteByArena(type, arena, companions));

            arena.onEnter(player);
        } else {
            arena = arcade.createArena(route);

            if (!arena.isLoaded()) {
                Arena finalArena = arena;

                new BukkitRunnable() {

                    @Override
                    public void run() {

                        if (finalArena.isLoaded()) {
                            cancel();

                            user.setOnlyState(PlayerState.PLAYING);

                            user.setRoute(transformRouteByArena(type, finalArena, companions));

                            finalArena.onEnter(player);
                        }
                    }
                }.runTaskTimer(BedWars.getInstance(), 0L, 1L);
            }
        }
    }

    protected ArcadeRoute transformRouteByArena(ArcadeType type, Arena arena, List<UUID> companions) {
        return ArcadeRoute.builder()
                .arcade(type)
                .slot(arena.getSlot())
                .arenaId(arena.id())
                .mapId(arena.getMap().getId())
                .companions(companions)
                .maxPlayers(arena.getMaxPlayers())
                .state(PlayerState.PLAYING)
                .build();
    }
}
