package br.lands.dev.event.command;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.util.Util;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class SetDieCommand implements CommandInheritor
{

    @Command(
            name = "setdie",
            aliases = {"sd"},
            group = GroupType.MOD_PLUS
    )
    public void setDie(BukkitCommandContext context)
    {

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        Game game = Event.getGame();

        if (game == null) {
            player.sendMessage("§cNão foi possível carregar os dados do jogo.");
            return;
        }

        Location location = player.getLocation();

        game.setDieSpawnPoint(location);

        player.sendMessage("§aLocalização de morte definida com sucesso! (X: %s, Y: %s, Z: %s)"
                .formatted(
                        Util.formatDouble(location.getBlockX()),
                        Util.formatDouble(location.getBlockY()),
                        Util.formatDouble(location.getBlockZ())
                ));
    }
}
