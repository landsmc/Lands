package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.list.cache.extra.ConfirmationCache;

import java.util.UUID;

public class HubCommand implements CommandInheritor {

    @Command(name = "lobby", aliases = {"l", "hub"})
    public void lobby(ProxyCommandContext context) {
        Account account = context.getAccount();

        if (account.inServer(ServerType.HUB)) {
            account.send("§cVocê já está conectado no Lobby Principal!");
            return;
        }

        UUID id = account.getId();
        String code = "hub_redirect";

        if (!ConfirmationCache.has(code, id) && account.getToggle().isConfirmHubEnabled() && !account.getServerType().isLobby()) {

            account.send("",
                    "§cDigite /" + context.getLabel() + " novamente para voltar ao lobby.",
                    "");

            ConfirmationCache.save(code, id);
        } else {
            ConfirmationCache.remove(code, id);

            account.redirectToLobby();
        }
    }
}
