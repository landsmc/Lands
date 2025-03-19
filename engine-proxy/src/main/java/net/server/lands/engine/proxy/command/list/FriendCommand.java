package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;

public class FriendCommand implements CommandInheritor {

    @Command(name = "amigo", aliases = {"friend"})
    public void friend(ProxyCommandContext context) {
        Profile profile = context.getProfile();


    }
}
