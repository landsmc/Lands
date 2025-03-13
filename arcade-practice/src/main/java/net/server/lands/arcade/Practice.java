package net.server.lands.arcade;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.server.enums.ServerType;

public class Practice extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Practice...");

        Engine.setServerType(ServerType.PRACTICE);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade");

        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        getLogger().info("Practice iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getManager().getArcade().unload();

        getLogger().info("Practice desligado com sucesso.");
    }
}
