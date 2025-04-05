package net.server.lands.authentication;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.server.enums.ServerType;

public class Authentication extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando...");

        Engine.setServerType(ServerType.AUTH);

        ServerOptions.DEFAULT_CHAT = false;
        ServerOptions.CHAT_ENABLED = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".authentication.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".authentication");

        getLogger().info("Plugin iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("Plugin desligado com sucesso.");
    }
}
