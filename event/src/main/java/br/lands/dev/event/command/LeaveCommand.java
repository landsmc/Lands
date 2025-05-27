package br.lands.dev.event.command;

import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.event.user.User;

public class LeaveCommand implements CommandInheritor {

    @Command(
            name = "sair",
            aliases = {"leave"}
    )
    public void leave(BukkitCommandContext context) {
        User user = (User) User.of(context.getPlayer().getUniqueId());

        user.getAccount().redirectToLobby();
    }
}
