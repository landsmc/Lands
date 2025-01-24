package br.minecraft.nord.engine.bukkit;

import lombok.Getter;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.backend.database.type.redis.listener.RedisListener;
import br.minecraft.nord.engine.bukkit.command.structure.BukkitCommandHandler;
import br.minecraft.nord.engine.bukkit.listener.ListenerHandler;
import br.minecraft.nord.engine.bukkit.service.BukkitService;
import br.minecraft.nord.engine.bukkit.service.filter.BukkitLogFilter;
import br.minecraft.nord.engine.bukkit.service.manager.Manager;
import br.minecraft.nord.engine.bukkit.service.manager.list.TaskManager;
import br.minecraft.nord.engine.bukkit.service.redis.RedisMessenger;
import br.minecraft.nord.engine.bukkit.service.server.BukkitServer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

public class BukkitEngine extends JavaPlugin {

    @Getter
    private static BukkitEngine instance;

    @Getter
    private static Manager manager;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Bukkit...");

        new BukkitLogFilter().handle();

        instance = this;

        Engine.load(getLogger(), new BukkitService(this), new BukkitServer());
    }

    @Override
    public void onEnable() {
        manager = new Manager();

        Engine.getServerData().handle(Bukkit.getMaxPlayers());

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".engine.bukkit.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".engine.bukkit");

        TaskManager.handle(this, Constant.SOURCE_DIR + ".engine.bukkit.service.task.list");

        getLogger().info("Bukkit inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        TaskManager.unload();

        Engine.unload();

        getLogger().info("Bukkit desligado com sucesso.");
    }
}
