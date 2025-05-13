package net.server.lands.event.command;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.CommandSender;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import net.server.lands.event.game.state.GameState;
import net.server.lands.event.user.User;

public class WinnerCommand implements CommandInheritor {

    @Command(
            name = "winner",
            aliases = {"vencedor"},
            group = GroupType.PRIME,
            onlyPlayer = false
    )
    public void winner(BukkitCommandContext context) {

        CommandSender sender = context.getSender();

        Game game = Event.getGame();

        if (!game.isState(GameState.PLAYING)) {
            sender.send("§cO evento ainda não iniciou.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getLabel() + " <jogador>.");
            return;
        }

        User target = (User) User.of(args[0]);

        if (target == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (game.hasWinner()) {
            sender.send("§cO evento já possui um vencedor!");
            return;
        }

        game.setWinner(target.getProfile().getId());

        game.setState(GameState.ENDING);

        sender.send("§aO vencedor foi definido com sucesso.");
    }
}
