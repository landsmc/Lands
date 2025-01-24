package br.minecraft.nord.hub;

import lombok.Getter;
import br.minecraft.nord.hub.architect.loader.ArchitectLoader;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.bukkit.BukkitEngine;
import br.minecraft.nord.engine.bukkit.api.option.ServerOptions;
import br.minecraft.nord.engine.bukkit.command.structure.BukkitCommandHandler;
import br.minecraft.nord.engine.bukkit.listener.ListenerHandler;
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
    }

    @Override
    public void onEnable() {
        super.onEnable();

        if (loader.getArchitect() == null) {
            getLogger().severe("Não foi possível carregar as configurações...");

            Bukkit.shutdown();
        } else
            loader.getArchitect().load();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".hub.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".hub");

        getLogger().info("Hub inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        loader.getArchitect().unload();

        getLogger().info("Hub desligado com sucesso.");
    }
}
