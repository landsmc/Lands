package br.lands.dev.event.command;

import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;

public class ClearMobsCommand implements CommandInheritor {

    @Command(
            name = "clearmobs",
            aliases = {"clmobs"},
            group = GroupType.PRIME,
            onlyPlayer = false
    )
    public void clearMobs(BukkitCommandContext context) {

        CommandSender sender = context.getSender();

        Game game = Event.getGame();

        if (game == null || game.getWorld() == null) {
            sender.send("§cO evento não está ativo ou o mundo não foi carregado.");
            return;
        }

        List<Entity> mobs = game.getWorld().getEntities().stream()
                .filter(entity -> !(entity instanceof Player) && entity.isValid())
                .toList();

        if (mobs.isEmpty()) {
            sender.send("§cNão há mobs para remover.");
            return;
        }

        int total = 0;
        for (Entity mob : mobs) {
            mob.remove();

            total++;
        }

        sender.send("§a%s mob%s removidos do evento.".formatted(
                Util.formatNumber(total),
                total > 1 ? "s" : ""
        ));
    }
}
