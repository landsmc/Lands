package br.minecraft.nord.engine.proxy;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.backend.database.type.redis.listener.RedisListener;
import br.minecraft.nord.engine.proxy.command.structure.ProxyCommandHandler;
import br.minecraft.nord.engine.proxy.listener.ListenerHandler;
import br.minecraft.nord.engine.proxy.service.ProxyService;
import br.minecraft.nord.engine.proxy.service.config.ConfigHandler;
import br.minecraft.nord.engine.proxy.service.filter.ProxyLogFilter;
import br.minecraft.nord.engine.proxy.service.redis.RedisMessenger;
import br.minecraft.nord.engine.proxy.service.server.ProxyServer;
import br.minecraft.nord.engine.proxy.service.task.UpdateTask;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ProxyEngine extends Plugin {

    @Getter
    private static ProxyEngine instance;

    @Getter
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

        new ProxyCommandHandler(this).handle(Constant.SOURCE_DIR + ".engine.proxy.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".engine.proxy");

        getProxy().getScheduler().schedule(this, new UpdateTask(config), 0, 1, TimeUnit.SECONDS);

        getLogger().info("Proxy inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        Engine.getReportData().clear();

        Engine.unload();

        getLogger().info("Proxy desligado com sucesso.");
    }
}
