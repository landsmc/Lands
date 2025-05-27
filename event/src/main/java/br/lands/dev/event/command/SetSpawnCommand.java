package br.lands.dev.event.command;

import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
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
