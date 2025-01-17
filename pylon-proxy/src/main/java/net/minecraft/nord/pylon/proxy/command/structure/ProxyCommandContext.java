package net.minecraft.nord.pylon.proxy.command.structure;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.minecraft.nord.pylon.command.CommandContext;
import net.minecraft.nord.pylon.proxy.ProxyPylon;

import java.util.UUID;

public class ProxyCommandContext extends CommandContext {

    public ProxyCommandContext(CommandSender sender, String[] args, String label, int subCommandCount) {
        super(new ProxyCommandSender(sender), args, label, subCommandCount);
    }

    public ProxiedPlayer getPlayer() {
        return getPlayer(getSender().getId());
    }

    public ProxiedPlayer getPlayer(UUID id) {
        return ProxyPylon.getInstance().getProxy().getPlayer(id);
    }

    public ProxiedPlayer getPlayer(String name) {
        return ProxyPylon.getInstance().getProxy().getPlayer(name);
    }
}
