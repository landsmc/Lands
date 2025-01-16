package net.minecraft.nord.pylon;

import net.md_5.bungee.api.chat.BaseComponent;

import java.util.UUID;

public interface Service {

    <T> T fetchPlayer(Class<T> playerClass, UUID id);

    <T> T fetchPlayer(Class<T> playerClass, String name);

    void send(UUID id, String... message);

    void send(UUID id, BaseComponent... message);

    void runTask(Runnable runnable);

    void runTask(Runnable runnable, long delay);

    void runTaskAsync(Runnable runnable);
}
