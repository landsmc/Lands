package net.minecraft.nord.pylon.proxy.service;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.minecraft.nord.pylon.proxy.ProxyPylon;
import net.minecraft.nord.pylon.service.Service;

import java.util.UUID;

@RequiredArgsConstructor
public class ProxyService implements Service {

    private final ProxyPylon pylon;

    @Override
    public <T> T fetchPlayer(Class<T> playerClass, UUID id) {
        ProxiedPlayer player = pylon.getProxy().getPlayer(id);

        return player != null ? playerClass.cast(player) : null;
    }

    @Override
    public <T> T fetchPlayer(Class<T> playerClass, String name) {
        ProxiedPlayer player = pylon.getProxy().getPlayer(name);

        return player != null ? playerClass.cast(player) : null;
    }

    @Override
    public boolean isOnlinePlayer(UUID id) {
        return pylon.getProxy().getPlayer(id) != null;
    }

    @Override
    public void send(UUID id, String... message) {
        ProxiedPlayer player = fetchPlayer(ProxiedPlayer.class, id);

        if (player != null) {
            for (String content : message)
                player.sendMessage(new TextComponent(content));
        }
    }

    @Override
    public void send(UUID id, BaseComponent... message) {
        ProxiedPlayer player = fetchPlayer(ProxiedPlayer.class, id);

        if (player != null)
            player.sendMessage(message);
    }

    @Override
    public void runTask(Runnable runnable) {
    }

    @Override
    public void runTask(Runnable runnable, long delay) {
    }

    @Override
    public void runTaskAsync(Runnable runnable) {
        pylon.getProxy().getScheduler().runAsync(pylon, runnable);
    }
}
