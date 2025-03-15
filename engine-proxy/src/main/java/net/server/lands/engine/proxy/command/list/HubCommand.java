package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.Engine;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;

public class HubCommand implements CommandInheritor {

    @Command(name = "lobby", aliases = {"l", "hub"})
    public void lobby(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (profile.inServer(ServerType.HUB)) {
            profile.send("§cVocê já está conectado no Lobby Principal!");
            return;
        }

        Server hub = Engine.getServerData().of(profile.getServerLobby());

        if (hub == null || hub.getServerInfo() == null || hub.isDead()) {
            profile.send("§cNão foi possível encontrar um lobby para você se conectar.");
            return;
        }

        profile.redirectTo(hub.getType());
    }
}
