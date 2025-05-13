package net.server.lands.event.command;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.event.user.User;

public class LeaveCommand implements CommandInheritor {

    @Command(
            name = "sair",
            aliases = {"leave"}
    )
    public void leave(BukkitCommandContext context) {
        User user = (User) User.of(context.getPlayer().getUniqueId());

        user.getProfile().redirectToLobby();
    }
}
