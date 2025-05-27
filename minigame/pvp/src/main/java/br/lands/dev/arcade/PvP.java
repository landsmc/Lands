package br.lands.dev.arcade;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import br.lands.dev.engine.server.enums.ServerType;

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
