package br.lands.dev.arcade.command;

import br.lands.dev.arcade.Practice;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.party.Party;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.Account;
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

        Account account = user.getAccount();

        Arena currentArena = user.getArena();

        if (currentArena.isState(RoomState.WAITING)) {
            player.sendMessage("§cVocê não pode buscar outras partidas!");
            return;
        }

        Arcade arcade = user.getArcade();

        ArcadeType type = arcade.getType();

        List<UUID> companions = new ArrayList<>();

        if (account.hasParty()) {
            Party party = account.getParty();

            if (!party.isChief(player.getUniqueId())) {
                player.sendMessage("§cApenas o líder da party pode buscar partidas.");
                return;
            }

            // É o líder da party
            companions.addAll(party.getPossibleReserves(currentArena));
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
