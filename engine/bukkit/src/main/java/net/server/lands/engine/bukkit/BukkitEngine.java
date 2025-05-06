package net.server.lands.engine.bukkit;

import net.server.lands.engine.bukkit.service.packet.PacketHandler;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.WorldUtil;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.listener.RedisListener;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.bukkit.service.BukkitExecutor;
import net.server.lands.engine.bukkit.service.filter.BukkitLogFilter;
import net.server.lands.engine.bukkit.service.manager.Manager;
import net.server.lands.engine.bukkit.service.manager.list.TaskManager;
import net.server.lands.engine.bukkit.service.redis.RedisMessenger;
import net.server.lands.engine.bukkit.service.server.BukkitServer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.CompletableFuture;

public class BukkitEngine extends JavaPlugin {

    @Getter
    private static BukkitEngine instance;

    @Getter
    private static Manager manager;

    private final String[] COMMANDS_TO_DISABLE = new String[]{
            "minecraft:",
            "icanhasbukkit", "?", "about", "help", "ban", "ban-ip", "banlist", "clear", "deop",
            "op", "difficulty", "effect", "enchant", "kick", "list", "me", "say", "gamerule",
            "scoreboard", "seed", "spawnpoint", "spreadplayers", "summon", "tell", "tellraw", "testfor",
            "testforblocks", "weather", "xp", "reload", "rl", "worldborder", "achievement",
            "blockdata", "clone", "defaultgamemode", "entitydata", "execute", "fill", "gamemode",
            "pardon", "pardon-ip", "replaceitem", "setidletimeout", "testforblock", "title",
            "trigger", "viaver", "ps", "holograms", "hd", "holo", "hologram", "restart", "filter",
            "packetlog", "?", "minecraft:gamerule", "minecraft:gm", "minecraft:gr",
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
        manager = new Manager();

        Bukkit.getWorlds().forEach(WorldUtil::setup);

        Engine.getServerData().handle(Bukkit.getMaxPlayers());

        CompletableFuture.runAsync(() -> new RedisListener(new RedisMessenger(), Constant.REDIS_CHANNELS_LIST).load());

        Engine.getExecutor().runTask(() -> BukkitUtil.removeCommand(this, COMMANDS_TO_DISABLE), 3L);

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".engine.bukkit.command.list");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".engine.bukkit");

        TaskManager.handle(this, Constant.SOURCE_DIR + ".engine.bukkit.service.task.list");
        PacketHandler.handle();

        getLogger().info("Engine iniciada com sucesso.");
    }

    @Override
    public void onDisable() {
        Engine.getProfileController().list().forEach(Profile::redirectToLobby);

        TaskManager.unload();

        Engine.unload();

        getLogger().info("Engine desligada com sucesso.");
    }
}
