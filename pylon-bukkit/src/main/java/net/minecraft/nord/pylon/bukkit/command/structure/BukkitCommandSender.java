package net.minecraft.nord.pylon.bukkit.command.structure;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class BukkitCommandSender implements CommandSender {

    private final org.bukkit.command.CommandSender sender;

    @Override
    public UUID getId() {
        return isPlayer() ? ((Player) sender).getUniqueId() : Constant.CONSOLE_ID;
    }

    @Override
    public String getName() {
        return isPlayer() ? sender.getName() : "CONSOLE";
    }

    @Override
    public void send(String... message) {
        sender.sendMessage(message);
    }

    @Override
    public void send(BaseComponent... message) {
        if (!isPlayer()) return;

        ((Player) sender).sendMessage(message);
    }

    @Override
    public boolean isPlayer() {
        return sender instanceof Player;
    }
}
