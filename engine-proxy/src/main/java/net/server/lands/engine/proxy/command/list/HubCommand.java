package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.list.cache.extra.ConfirmationCache;

import java.util.UUID;

public class HubCommand implements CommandInheritor {

    @Command(name = "lobby", aliases = {"l", "hub"})
    public void lobby(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        if (profile.inServer(ServerType.HUB)) {
            profile.send("§cVocê já está conectado no Lobby Principal!");
            return;
        }

        UUID id = profile.getId();
        String code = "hub_redirect";

        if (!ConfirmationCache.has(code, id) && profile.getToggle().isConfirmHubEnabled() && !profile.getServerType().isLobby()) {

            profile.send("",
                    "§cDigite /" + context.getLabel() + " novamente para voltar ao lobby.",
                    "");

            ConfirmationCache.save(code, id);
        } else {
            ConfirmationCache.remove(code, id);

            profile.redirectToLobby();
        }
    }
}
