package br.lands.dev.hub.command;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.npc.list.client.NpcClient;
import br.lands.dev.engine.bukkit.api.npc.touch.Touch;
import br.lands.dev.engine.bukkit.api.npc.touch.TouchType;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import org.bukkit.entity.Player;

public class PluginReloadCommand implements CommandInheritor {

    @Command(name = "teste", group = GroupType.CEO)
    public void teste(BukkitCommandContext context) {
        Player player = context.getPlayer();
        NpcClient client = BukkitEngine.getManager().getNpc().spawnClient(player, player.getLocation().clone(), Constant.MANOEL_SKIN_VALUE, Constant.MANOEL_SKIN_SIGNATURE);
        client.setContact(true);
        client.setTouch((player1, touchType) -> {
            player.sendMessage("SEU MERDA!");
            player1.sendMessage("SEU MERDA!");
        });

        client.display();
    }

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
