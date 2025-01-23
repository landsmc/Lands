package net.minecraft.nord.pylon.proxy;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.backend.database.type.redis.listener.RedisListener;
import net.minecraft.nord.pylon.proxy.command.structure.ProxyCommandHandler;
import net.minecraft.nord.pylon.proxy.event.list.update.UpdateEvent;
import net.minecraft.nord.pylon.proxy.listener.ListenerHandler;
import net.minecraft.nord.pylon.proxy.service.ProxyService;
import net.minecraft.nord.pylon.proxy.service.config.ConfigHandler;
import net.minecraft.nord.pylon.proxy.service.filter.ProxyLogFilter;
import net.minecraft.nord.pylon.proxy.service.redis.RedisMessenger;
import net.minecraft.nord.pylon.proxy.service.server.ProxyServer;
import net.minecraft.nord.pylon.proxy.service.task.UpdateTask;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ProxyPylon extends Plugin {

    @Getter
    private static ProxyPylon instance;

    @Getter
    private JsonObject config;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Pylon...");

        new ProxyLogFilter().handle();

        instance = this;

        Pylon.load(getLogger(), new ProxyService(this), new ProxyServer());
    }

    @Override
    public void onEnable() {
        // Iniciando configuração do config.json
        this.config = ConfigHandler.handle(this);

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        Pylon.getServerData().handle(800);

        new ProxyCommandHandler(this).handle(Constant.SOURCE_DIR + ".pylon.proxy.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".pylon.proxy");

        getProxy().getScheduler().schedule(this, new UpdateTask(config), 0, 1, TimeUnit.SECONDS);

        getLogger().info("Pylon inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        Pylon.getReportData().clear();

        Pylon.unload();

        getLogger().info("Proxy desligado com sucesso.");
    }
}
