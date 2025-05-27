package br.lands.dev.engine.bukkit.command.list;

import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;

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
