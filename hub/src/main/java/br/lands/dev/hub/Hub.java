package br.lands.dev.hub;

import br.lands.dev.hub.host.HostService;
import lombok.Getter;
import br.lands.dev.hub.architect.loader.ArchitectLoader;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import org.bukkit.Bukkit;

public class Hub extends BukkitEngine {

    @Getter
    private static ArchitectLoader loader;

    @Getter
    private static HostService hostService;

    @Override
    public void onLoad() {
        super.onLoad();
        saveDefaultConfig();

        getLogger().info("Iniciando Hub...");

        loader = new ArchitectLoader();
        loader.handle(this);

        Engine.setServerType(loader.getArchitect().getServer());

        ServerOptions.SPAWN_CREATURES = true;
        ServerOptions.DEFAULT_CHAT = false;

        ServerOptions.CAN_DRAG_PLAYER_INVENTORY = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        hostService = new HostService();
        hostService.onEnable();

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
