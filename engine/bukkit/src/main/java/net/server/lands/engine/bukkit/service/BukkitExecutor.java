package net.server.lands.engine.bukkit.service;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.executor.Executor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class BukkitExecutor implements Executor {

    private final BukkitEngine engine;

    @Override
    public <T> T fetchPlayer(Class<T> playerClass, UUID id) {
        Player player = engine.getServer().getPlayer(id);

        return player != null ? playerClass.cast(player) : null;
    }

    @Override
    public <T> T fetchPlayer(Class<T> playerClass, String name) {
        Player player = engine.getServer().getPlayer(name);

        return player != null ? playerClass.cast(player) : null;
    }

    @Override
    public boolean isOnlinePlayer(UUID id) {
        return engine.getServer().getPlayer(id) != null;
    }

    @Override
    public List<UUID> getOnlinePlayers() {
        return engine.getServer().getOnlinePlayers().stream().map(Entity::getUniqueId).collect(Collectors.toList());
    }

    @Override
    public void send(UUID id, String... message) {
        Player player = engine.getServer().getPlayer(id);

        if (player != null)
            player.sendMessage(message);
    }

    @Override
    public void send(UUID id, BaseComponent... message) {
        Player player = engine.getServer().getPlayer(id);

        if (player != null)
            player.sendMessage(message);
    }

    @Override
    public void execute(String command) {
        if (BukkitCommandHandler.getCommandCache().containsKey(command.toLowerCase()))
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        else
            new ServerCommandMessage(command, ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
    }

    @Override
    public void runTask(Runnable runnable) {
        MinecraftServer.getServer().postToMainThread(runnable);
    }

    @Override
    public void runTask(Runnable runnable, long delay) {
        engine.getServer().getScheduler().runTaskLater(engine, runnable, delay);
    }

    @Override
    public void runTaskAsync(Runnable runnable) {
        engine.getServer().getScheduler().runTaskAsynchronously(engine, runnable);
    }
}
