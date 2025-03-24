package net.server.lands.authentication;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.server.enums.ServerType;

public class Authentication extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando...");

        Engine.setServerType(ServerType.AUTH);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        getLogger().info("Plugin iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("Plugin desligado com sucesso.");
    }
}
