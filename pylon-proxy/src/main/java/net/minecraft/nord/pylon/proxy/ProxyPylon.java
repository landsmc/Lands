package net.minecraft.nord.pylon.proxy;

import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.proxy.command.structure.ProxyCommandHandler;
import net.minecraft.nord.pylon.proxy.listener.ListenerHandler;
import net.minecraft.nord.pylon.proxy.service.ProxyService;
import net.minecraft.nord.pylon.proxy.service.filter.ProxyLogFilter;

public class ProxyPylon extends Plugin {

    @Getter
    private static ProxyPylon instance;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Proxy...");

        new ProxyLogFilter().handle();

        instance = this;

        Pylon.load(getLogger(), new ProxyService(this));
    }

    @Override
    public void onEnable() {

        new ProxyCommandHandler(this).handle(Constant.SOURCE_DIR + ".pylon.proxy.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".pylon.proxy");

        getLogger().info("Proxy inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        Pylon.unload();

        getLogger().info("Proxy desligado com sucesso.");
    }
}
