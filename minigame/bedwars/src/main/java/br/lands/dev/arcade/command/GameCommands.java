package br.lands.dev.arcade.command;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.menu.custom.CustomRoomMenu;
import br.lands.dev.arcade.menu.game.TeamTrackerMenu;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.user.User;
import br.lands.dev.arcade.user.context.objects.tracker.UserTracker;
import br.lands.dev.engine.api.arcade.objects.room.custom.RoomCustom;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import org.bukkit.entity.Player;

public class GameCommands implements CommandInheritor {

    @Command(name = "bussola", aliases = {"compass"})
    public void compass(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.getArena().isState(RoomState.PLAYING)) {
            player.sendMessage("§cEste comando está indisponível no momento.");
            return;
        }

        UserTracker tracker = user.getContext().getTracker();

        if (tracker.isValid()) {
            Team team = tracker.getTeam();

            player.sendMessage("§cVocê está rastreando o " + team.getColor() + "Time " + team.getName() + "§c.");
            return;
        }

        new TeamTrackerMenu(player, user.getArena()).build();
    }

    @Command(name = "menu")
    public void menu(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        if (!arena.isCustom()) {
            player.sendMessage("§cVocê não está em uma sala customizada.");
            return;
        }

        RoomCustom custom = arena.getCustom();

        if (!custom.isAuthor(player.getUniqueId())) {
            player.sendMessage("§cVocê não é o autor da sala customizada.");
            return;
        }

        new CustomRoomMenu(player, arena).build();
    }
}
