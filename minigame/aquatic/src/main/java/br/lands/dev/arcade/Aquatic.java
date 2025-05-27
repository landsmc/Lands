package br.lands.dev.arcade;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import br.lands.dev.engine.server.enums.ServerType;

public class Aquatic extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Aquatic...");

        saveDefaultConfig();

        // Configurações do Servidor
        ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE = false;
        ServerOptions.DAMAGE_ENABLED = true;

        ServerOptions.DEFAULT_CHAT = false;

        ServerOptions.BLOCK_PLACE = true;
        ServerOptions.BLOCK_BREAK = true;

        ServerOptions.BLOCK_INTERACTION_ENABLED = true;

        Engine.setServerType(ServerType.AQUATIC);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade.listener");

        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        getLogger().info("Aquatic iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        getManager().getArcade().unload();

        super.onDisable();

        getLogger().info("Aquatic desligado com sucesso.");
    }
}
