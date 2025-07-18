package br.lands.dev.engine.proxy;

import br.lands.dev.engine.proxy.service.server.discord.ProxyDiscord;
import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.plugin.Plugin;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.listener.RedisListener;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandHandler;
import br.lands.dev.engine.proxy.listener.ListenerHandler;
import br.lands.dev.engine.proxy.service.ProxyExecutor;
import br.lands.dev.engine.proxy.service.config.ConfigHandler;
import br.lands.dev.engine.proxy.service.filter.ProxyLogFilter;
import br.lands.dev.engine.proxy.service.redis.RedisMessenger;
import br.lands.dev.engine.proxy.service.server.ProxyServer;
import br.lands.dev.engine.proxy.service.task.UpdateTask;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class ProxyEngine extends Plugin {

    @Getter
    private static ProxyEngine instance;

    private JsonObject config;
    private ProxyDiscord discord;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Proxy...");

        new ProxyLogFilter().handle();

        instance = this;

        Engine.load(getLogger(), new ProxyExecutor(this), new ProxyServer());
    }

    @Override
    public void onEnable() {
        // Iniciando configuração do config.json
        this.config = ConfigHandler.handle(this);
        try {
            discord = new ProxyDiscord("MTM5NTYzMDUzOTg2MzQ5NDcyNw.GKSuKG.gYazN8vcv35jcqvlUf2uxQtnC0NK5lvAjQGqXc");
            getLogger().fine("> A conexão com o bot foi estabelecida com sucesso.");
        } catch (Exception ex) {
            getLogger().warning("> Ocorreu um problema ao se conectar com o bot: " + ex.getMessage());
        }

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        Engine.getServerData().handle(800);

        new ProxyCommandHandler(this).handle(Constant.SOURCE_DIR + ".engine.proxy.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".engine.proxy");

        getProxy().getScheduler().schedule(this, new UpdateTask(config), 0, 1, TimeUnit.SECONDS);

        getProxy().getScheduler().schedule(this, () -> CompletableFuture.runAsync(() -> Engine.getPaymentData().checkPayments()), 0, 30, TimeUnit.SECONDS);

        getLogger().info("Proxy inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        Engine.getReportData().clear();
        Engine.getPartyData().clear();
        Engine.unload();
        discord.onDisable();
        getLogger().info("Proxy desligado com sucesso.");
    }
}
