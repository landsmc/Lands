package net.minecraft.nord.pylon.bukkit.service;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.nord.pylon.bukkit.BukkitPylon;
import net.minecraft.nord.pylon.service.Service;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class BukkitService implements Service {

    private final BukkitPylon pylon;

    @Override
    public <T> T fetchPlayer(Class<T> playerClass, UUID id) {
        Player player = pylon.getServer().getPlayer(id);

        return player != null ? playerClass.cast(player) : null;
    }

    @Override
    public <T> T fetchPlayer(Class<T> playerClass, String name) {
        Player player = pylon.getServer().getPlayer(name);

        return player != null ? playerClass.cast(player) : null;
    }

    @Override
    public boolean isOnlinePlayer(UUID id) {
        return pylon.getServer().getPlayer(id) != null;
    }

    @Override
    public void send(UUID id, String... message) {
        Player player = pylon.getServer().getPlayer(id);

        if (player != null)
            player.sendMessage(message);
    }

    @Override
    public void send(UUID id, BaseComponent... message) {
        Player player = pylon.getServer().getPlayer(id);

        if (player != null)
            player.sendMessage(message);
    }

    @Override
    public void runTask(Runnable runnable) {
        pylon.getServer().getScheduler().runTask(pylon, runnable);
    }

    @Override
    public void runTask(Runnable runnable, long delay) {
        pylon.getServer().getScheduler().runTaskLater(pylon, runnable, delay);
    }

    @Override
    public void runTaskAsync(Runnable runnable) {
        pylon.getServer().getScheduler().runTaskAsynchronously(pylon, runnable);
    }
}
