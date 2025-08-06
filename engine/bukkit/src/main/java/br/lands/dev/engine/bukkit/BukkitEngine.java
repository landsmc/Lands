package br.lands.dev.engine.bukkit;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.service.packet.PacketHandler;
import br.lands.dev.engine.bukkit.util.bossbar.controller.BossbarController;
import br.lands.dev.engine.util.list.WorldUtil;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import lombok.Getter;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.listener.RedisListener;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import br.lands.dev.engine.bukkit.service.BukkitExecutor;
import br.lands.dev.engine.bukkit.service.filter.BukkitLogFilter;
import br.lands.dev.engine.bukkit.service.manager.Manager;
import br.lands.dev.engine.bukkit.service.manager.list.TaskManager;
import br.lands.dev.engine.bukkit.service.redis.RedisMessenger;
import br.lands.dev.engine.bukkit.service.server.BukkitServer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

@Getter
public class BukkitEngine extends JavaPlugin {

    @Getter
    private static BukkitEngine instance;

    @Getter
    private static Manager manager;

    private BossbarController bossbarController;

    private final String[] COMMANDS_TO_DISABLE = new String[]{
            "minecraft:",
            "icanhasbukkit", "?", "about", "help", "ban", "ban-ip", "banlist", "clear", "deop",
            "op", "difficulty", "enchant", "kick", "list", "me", "say",
            "scoreboard", "seed", "spawnpoint", "spreadplayers", "summon", "tell", "tellraw", "testfor",
            "testforblocks", "weather", "xp", "reload", "rl", "worldborder", "achievement",
            "blockdata", "clone", "defaultgamemode", "entitydata", "execute", "fill", "gamemode",
            "pardon", "pardon-ip", "replaceitem", "setidletimeout", "testforblock", "title",
            "trigger", "viaver", "ps", "holograms", "hd", "holo", "hologram", "restart", "filter",
            "packetlog", "?", "minecraft:gm", "minecraft:gr",
            "minecraft:kill", "minecraft:pl", "minecraft:plugin", "minecraft:plugins", "minecraft:save-all",
            "give", "minecraft:give", "minecraft:list", "minecraft:save-off", "minecraft:save-on", "minecraft:setblock", "minecraft:setworldspawn",
            "minecraft:time", "ver", "version", "minecraft:stop",
            "minecraft:ver", "minecraft:version", "minecraft:playsound", "playsound", "particle", "minecraft:particle",
            "packet", "packet_filter", "pl", "plugin", "plugins", "list", "minecraft:list",
            "protocol", "protocollib:packet", "protocollib:packet_filter", "protocollib:protocol",
            "viaversion:viaversion", "viaversion", "viaversion:vvbukkit", "vvbukkit", "save-on", "save-off", "setblock",
            "setworldspawn", "kill", "minecraft:tp", "swm"
    };

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Bukkit...");

        new BukkitLogFilter().handle();

        instance = this;

        Engine.setJavaPlugin(this);

        Engine.load(getLogger(), new BukkitExecutor(this), new BukkitServer());
    }

    @Override
    public void onEnable() {
        WorldUtil.removeWorldsData(this);

        manager = new Manager();
        bossbarController = new BossbarController(this);

        Bukkit.getWorlds().forEach(WorldUtil::setup);

        Engine.getServerData().handle(Bukkit.getMaxPlayers());

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        BukkitUtil.removeCommand(this, COMMANDS_TO_DISABLE);

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".engine.bukkit.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".engine.bukkit");

        TaskManager.handle(this, Constant.SOURCE_DIR + ".engine.bukkit.service.task.list");
        PacketHandler.handle();

        getLogger().info("Engine iniciada com sucesso.");
    }

    @Override
    public void onDisable() {
        Engine.getAccountController().list().forEach(Account::redirectToLobby);

        TaskManager.unload();

        Engine.unload();

        getLogger().info("Engine desligada com sucesso.");
    }
}
