package net.server.lands.arcade;

import de.tr7zw.changeme.nbtapi.NBT;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.server.enums.ServerType;

public class BedWars extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando...");

        saveDefaultConfig();

        Engine.setServerType(ServerType.BEDWARS);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        if (!NBT.preloadApi()) {
            getLogger().warning("NBT-API wasn't initialized properly, disabling the plugin");

            getPluginLoader().disablePlugin(this);
            return;
        }

        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade");

        getLogger().info("Plugin iniciado com sucesso!");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("Plugin desligado com sucesso!");
    }
}
