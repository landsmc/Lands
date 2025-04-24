package net.server.lands.arcade.command;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.menu.custom.CustomRoomMenu;
import net.server.lands.arcade.menu.game.TeamTrackerMenu;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.context.objects.tracker.UserTracker;
import net.server.lands.engine.api.arcade.objects.room.custom.RoomCustom;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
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
