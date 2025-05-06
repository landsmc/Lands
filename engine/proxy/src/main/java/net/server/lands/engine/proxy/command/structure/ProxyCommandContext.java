package net.server.lands.engine.proxy.command.structure;

import net.server.lands.engine.Engine;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.server.lands.engine.command.CommandContext;
import net.server.lands.engine.proxy.ProxyEngine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProxyCommandContext extends CommandContext {

    public ProxyCommandContext(CommandSender sender, String[] args, String label, int subCommandCount) {
        super(new ProxyCommandSender(sender), args, label, subCommandCount);
    }

    public ProxiedPlayer getPlayer() {
        return getPlayer(getSender().getId());
    }

    public ProxiedPlayer getPlayer(UUID id) {
        return ProxyEngine.getInstance().getProxy().getPlayer(id);
    }

    public ProxiedPlayer getPlayer(String name) {
        return ProxyEngine.getInstance().getProxy().getPlayer(name);
    }

    public List<String> getPlayersNames() {
        return Engine.getExecutor().getOnlinePlayers()
                .stream()
                .map(id -> {
                    ProxiedPlayer player = getPlayer(id);

                    return player.getName();
                })
                .collect(Collectors.toList());
    }

    public List<String> getSubCommands() {
        return new ArrayList<>(ProxyCommandHandler.getCommandCache().keySet()).stream()
                .filter(command -> command.startsWith(getLabel()) && command.split("\\.").length >= 2)
                .map(command -> command.split("\\.")[1])
                .sorted(Comparator.comparing(String::toLowerCase))
                .collect(Collectors.toList());
    }
}
