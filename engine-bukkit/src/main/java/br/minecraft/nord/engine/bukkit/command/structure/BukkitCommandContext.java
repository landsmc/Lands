package br.minecraft.nord.engine.bukkit.command.structure;

import br.minecraft.nord.engine.command.CommandContext;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class BukkitCommandContext extends CommandContext {

    public BukkitCommandContext(CommandSender sender, String[] args, String label, int subCommandCount) {
        super(new BukkitCommandSender(sender), args, label, subCommandCount);
    }

    public Player getPlayer() {
        return getPlayer(getSender().getId());
    }

    public Player getPlayer(UUID id) {
        return Bukkit.getPlayer(id);
    }

    public Player getPlayer(String name) {
        return Bukkit.getPlayer(name);
    }
}
