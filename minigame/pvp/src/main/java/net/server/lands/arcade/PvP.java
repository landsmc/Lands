package net.server.lands.arcade;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.server.enums.ServerType;

public class PvP extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        /* Configurações do Servidor */
        ServerOptions.DAMAGE_ENABLED = true;
        ServerOptions.DROP_ITEM_ENABLED = true;

        ServerOptions.DEFAULT_CHAT = false;

        saveDefaultConfig();

        Engine.setServerType(ServerType.PVP);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        /* Iniciando Comandos/Eventos */
        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade");

        getLogger().info("PvP iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        getManager().getArcade().unload();

        super.onDisable();

        getLogger().info("PvP encerrado com sucesso.");
    }
}
