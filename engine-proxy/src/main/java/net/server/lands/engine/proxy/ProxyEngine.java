package net.server.lands.engine.proxy;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.plugin.Plugin;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.listener.RedisListener;
import net.server.lands.engine.proxy.command.structure.ProxyCommandHandler;
import net.server.lands.engine.proxy.listener.ListenerHandler;
import net.server.lands.engine.proxy.service.ProxyService;
import net.server.lands.engine.proxy.service.config.ConfigHandler;
import net.server.lands.engine.proxy.service.filter.ProxyLogFilter;
import net.server.lands.engine.proxy.service.redis.RedisMessenger;
import net.server.lands.engine.proxy.service.server.ProxyServer;
import net.server.lands.engine.proxy.service.task.UpdateTask;
import net.server.lands.engine.server.Server;

import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class ProxyEngine extends Plugin {

    @Getter
    private static ProxyEngine instance;

    private JsonObject config;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Proxy...");

        new ProxyLogFilter().handle();

        instance = this;

        Engine.load(getLogger(), new ProxyService(this), new ProxyServer());
    }

    @Override
    public void onEnable() {
        // Iniciando configuração do config.json
        this.config = ConfigHandler.handle(this);

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        Engine.getServerData().handle(800);

        Server server = Engine.getLocalServer();

        if (server != null)
            server.setWhitelist(true, Collections.emptySet(), Collections.emptySet());

        new ProxyCommandHandler(this).handle(Constant.SOURCE_DIR + ".engine.proxy.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".engine.proxy");

        getProxy().getScheduler().schedule(this, new UpdateTask(config), 0, 1, TimeUnit.SECONDS);

        getLogger().info("Proxy inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        Engine.getReportData().clear();
        Engine.getPartyData().clear();

        Engine.getProfileData().refreshAll();

        Engine.unload();

        getLogger().info("Proxy desligado com sucesso.");
    }
}
