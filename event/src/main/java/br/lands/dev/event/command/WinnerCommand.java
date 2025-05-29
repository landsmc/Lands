package br.lands.dev.event.command;

import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.state.GameState;
import br.lands.dev.event.user.User;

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

        game.setWinner(target.getAccount().getId());

        game.setState(GameState.ENDING);

        game.getAllUsers().forEach(game::handleSidebar);

        sender.send("§aO vencedor foi definido com sucesso.");
    }
}
