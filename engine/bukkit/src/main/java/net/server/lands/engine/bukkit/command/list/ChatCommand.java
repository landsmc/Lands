package net.server.lands.engine.bukkit.command.list;

import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;

public class ChatCommand implements CommandInheritor {

    @Command(name = "chat", group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void chat(BukkitCommandContext context) {
        String label = "/" + context.getLabel();

        context.getSender().send("§cUso do " + label + ":",
                "§c* " + label + " stats - §eAtive ou desative o chat.",
                "§c* " + label + " clear (Ou /cc) - §eLimpe o chat global.");
    }

    @Command(name = "chat.stats", aliases = {"chs"}, group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void chatStats(BukkitCommandContext context) {
        ServerOptions.CHAT_ENABLED = !ServerOptions.CHAT_ENABLED;

        broadcast(ServerOptions.CHAT_ENABLED
                ? "§aO chat do servidor foi ativado."
                : "§cO chat do servidor foi desativado.");
    }

    @Command(name = "chat.clear", aliases = {"cc"}, group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void chatClear(BukkitCommandContext context) {
        for (int i = 0; i < 100; i++)
            broadcast("");

        broadcast("§aO chat global foi limpo.");
    }
}
