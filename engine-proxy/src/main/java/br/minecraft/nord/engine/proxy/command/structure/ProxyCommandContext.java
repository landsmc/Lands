package br.minecraft.nord.engine.proxy.command.structure;

import br.minecraft.nord.engine.Engine;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import br.minecraft.nord.engine.command.CommandContext;
import br.minecraft.nord.engine.proxy.ProxyEngine;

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
        return Engine.getService().getOnlinePlayers()
                .stream()
                .map(id -> {
                    ProxiedPlayer player = getPlayer(id);

                    return player.getName();
                })
                .collect(Collectors.toList());
    }
}
