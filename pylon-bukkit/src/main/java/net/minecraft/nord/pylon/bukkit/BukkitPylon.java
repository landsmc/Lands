package net.minecraft.nord.pylon.bukkit;

import lombok.Getter;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.backend.database.type.redis.listener.RedisListener;
import net.minecraft.nord.pylon.bukkit.command.structure.BukkitCommandHandler;
import net.minecraft.nord.pylon.bukkit.listener.ListenerHandler;
import net.minecraft.nord.pylon.bukkit.service.BukkitService;
import net.minecraft.nord.pylon.bukkit.service.filter.BukkitLogFilter;
import net.minecraft.nord.pylon.bukkit.service.manager.Manager;
import net.minecraft.nord.pylon.bukkit.service.manager.list.TaskManager;
import net.minecraft.nord.pylon.bukkit.service.redis.RedisMessenger;
import net.minecraft.nord.pylon.bukkit.service.server.BukkitServer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

public class BukkitPylon extends JavaPlugin {

    @Getter
    private static BukkitPylon instance;

    @Getter
    private static Manager manager;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Pylon...");

        new BukkitLogFilter().handle();

        instance = this;

        Pylon.load(getLogger(), new BukkitService(this), new BukkitServer());
    }

    @Override
    public void onEnable() {
        manager = new Manager();

        Pylon.getServerData().handle(Bukkit.getMaxPlayers());

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".pylon.bukkit.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".pylon.bukkit");

        TaskManager.handle(this, Constant.SOURCE_DIR + ".pylon.bukkit.service.task.list");

        getLogger().info("Pylon inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        TaskManager.unload();

        Pylon.unload();

        getLogger().info("Pylon desligado com sucesso.");
    }
}
