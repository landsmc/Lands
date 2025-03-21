package net.server.lands.arcade.command;

import net.server.lands.arcade.user.User;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import org.bukkit.entity.Player;

public class PlayAgainCommand implements CommandInheritor {

    @Command(name = "playagain", aliases = {"pagain"})
    public void playAgain(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());


    }
}
