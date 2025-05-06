package net.server.lands.engine.executor;

import net.md_5.bungee.api.chat.BaseComponent;

import java.util.List;
import java.util.UUID;

public interface Executor {

    <T> T fetchPlayer(Class<T> playerClass, UUID id);

    <T> T fetchPlayer(Class<T> playerClass, String name);

    boolean isOnlinePlayer(UUID id);

    List<UUID> getOnlinePlayers();

    void send(UUID id, String... message);

    void send(UUID id, BaseComponent... message);

    void execute(String command);

    void runTask(Runnable runnable);

    void runTask(Runnable runnable, long delay);

    void runTaskAsync(Runnable runnable);
}
