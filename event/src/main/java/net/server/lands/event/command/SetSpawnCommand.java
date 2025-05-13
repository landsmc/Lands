package net.server.lands.event.command;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import org.bukkit.entity.Player;

public class SetSpawnCommand implements CommandInheritor {

    @Command(
            name = "setspawn",
            group = GroupType.PRIME
    )
    public void setSpawn(BukkitCommandContext context) {
        Player player = context.getPlayer();

        Game game = Event.getGame();

        game.setSpawn(player.getLocation());

        player.sendMessage("§aO spawn foi definido com sucesso.");
    }
}
