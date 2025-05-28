package br.lands.dev.hub.command;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;

public class PluginReloadCommand implements CommandInheritor {

    @Command(
            name = "pluginreload",
            aliases = {"pr"},
            group = GroupType.ADMIN,
            onlyPlayer = false
    )
    public void pluginReload(BukkitCommandContext context) {

        CommandSender sender = context.getSender();

        Architect architect = Hub.getLoader().getArchitect();

        if (architect == null) {
            sender.send("§cNenhuma arquitetura foi definida no servidor.");
            return;
        }

        Hub.getLoader().handle(Hub.getInstance());

        sender.send("§aO plugin foi recarregado com sucesso.");
    }
}
