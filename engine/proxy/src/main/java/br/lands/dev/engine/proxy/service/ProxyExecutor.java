package br.lands.dev.engine.proxy.service;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import br.lands.dev.engine.proxy.ProxyEngine;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandHandler;
import br.lands.dev.engine.executor.Executor;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ProxyExecutor implements Executor {

    private final ProxyEngine pylon;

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
    public List<UUID> getOnlinePlayers() {
        return pylon.getProxy().getPlayers().stream().map(ProxiedPlayer::getUniqueId).collect(Collectors.toList());
    }

    @Override
    public void execute(String command) {
        if (ProxyCommandHandler.getCommandCache().containsKey(command.toLowerCase()))
            ProxyServer.getInstance().getPluginManager().dispatchCommand(ProxyServer.getInstance().getConsole(), command);
        else
            new ServerCommandMessage(command, AccountCommandProcessMessage.CommandServerType.BUKKIT).submit();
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
    public void sync(Runnable runnable) {
        ProxyServer.getInstance().getScheduler().schedule(pylon, runnable, 0, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    @Override
    public void sync(Runnable runnable, long delay) {
        ProxyServer.getInstance().getScheduler().schedule(
                pylon,
                runnable,
                delay,
                TimeUnit.MILLISECONDS
        );
    }

    @Override
    public void async(Runnable runnable) {
        pylon.getProxy().getScheduler().runAsync(pylon, runnable);
    }
}
