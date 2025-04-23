package net.server.lands.arcade.game.arena.state;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;

import java.util.List;

public class ArenaStateExecutor {

    public static void handle(Arena arena, RoomState state) {

        List<User> users = arena.getUsers();

        Arcade arcade = arena.getArcade();

        switch (state) {
            case WAITING -> {
                arena.setTime(0);

                users.forEach(arcade::handleSidebar);
            }

            case STARTING -> {

            }

            case PLAYING -> {

            }

            case ENDING -> {

            }

            case RESET -> {

            }
        }
    }
}
