package net.server.lands.hub;

import lombok.Getter;
import net.server.lands.hub.architect.loader.ArchitectLoader;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import org.bukkit.Bukkit;

public class Hub extends BukkitEngine {

    @Getter
    private static ArchitectLoader loader;

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Hub...");

        loader = new ArchitectLoader(this);

        Engine.setServerType(loader.getArchitect().getServer());

        ServerOptions.SPAWN_CREATURES = true;
        ServerOptions.DEFAULT_CHAT = false;

        ServerOptions.CAN_DRAG_PLAYER_INVENTORY = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        if (loader.getArchitect() == null) {
            getLogger().severe("Não foi possível carregar as configurações...");

            Bukkit.shutdown();
        } else {
            loader.getArchitect().load();

            Engine.getCollectibleController().handle(this, Constant.SOURCE_DIR + ".engine.api.collectible.type");

            new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".hub");
            new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".hub");

            getLogger().info("Hub inicializado com sucesso.");
        }

    }

    @Override
    public void onDisable() {
        loader.getArchitect().unload();

        super.onDisable();

        getLogger().info("Hub desligado com sucesso.");
    }
}
