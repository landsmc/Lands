package net.server.lands.engine.bukkit.service.manager.list;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.payload.ArcadePayload;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.util.list.loader.ClassLoader;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;

@Getter
public class ArcadeManager {

    private final Set<ArcadeHandler> arcades = new CopyOnWriteArraySet<>();

    private List<Class<?>> classList = new ArrayList<>();

    public void handle(JavaPlugin plugin, String source) {
        this.classList = ClassLoader.getClassesForPackage(plugin, source);

        // Removendo os arquivos .slime
        SlimeWorldApi.removeWorldsFromFileLoader();

        // Removendo os payloads do servidor
        Engine.getArcadeData().clear(Engine.getServerType());

        FileConfiguration config = plugin.getConfig();
        ConfigurationSection section = config.getConfigurationSection("modes");

        section.getKeys(false).forEach(name -> {
            try {
                String directory = section.getString(name + ".directory");
                int minRooms = section.getInt(name + ".min");
                int maxRooms = section.getInt(name + ".max");

                ArcadeHandler arcade = (ArcadeHandler) read(name)
                        .getConstructor(String.class, Integer.class, Integer.class)
                        .newInstance(directory, minRooms, maxRooms);

                arcade.handle();

                Engine.getArcadeData().save(arcade);
                Bukkit.getPluginManager().registerEvents(arcade, plugin);

                arcades.add(arcade);
            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "Não foi possível iniciar o jogo " + name, e);
            }
        });
    }

    public void unload() {
        SlimeWorldApi.removeWorldsFromFileLoader();

        arcades.forEach(ArcadeHandler::disable);

        Engine.getArcadeData().clear(Engine.getServerType());

        arcades.clear();
    }

    public void update() {
        if (arcades.isEmpty()) return;

        arcades.forEach(arcade -> {
            ArcadePayload payload = Engine.getArcadeData().fromType(arcade.getType());

            if (payload != null)
                payload.update(arcade);
        });
    }

    public Class<?> read(String name) {
        return classList.stream().filter(arcade -> arcade.getSimpleName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public ArcadeHandler read(ArcadeType type) {
        return arcades.stream().filter(arcade -> arcade.getType().equals(type)).findFirst().orElse(null);
    }

    public ArcadeHandler getArcade(String name) {
        return arcades.stream().filter(game -> game.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public Room getRandomArena(ArcadeType type) {
        ArcadeHandler arcade = read(type);

        if (arcade == null || arcade.getArenas().isEmpty()) return null;

        return arcade.getArenas().stream().findFirst().orElse(null);
    }

    public Room getArena(World world) {
        return getArenas().stream().filter(room -> room.getWorld().equals(world)).findFirst().orElse(null);
    }

    public List<Room> getArenas() {
        List<Room> list = new ArrayList<>();

        arcades.forEach(arcade -> list.addAll(arcade.getArenas()));

        return list;
    }

    public List<Room> getArenas(ArcadeType category) {
        ArcadeHandler arcade = read(category);

        return arcade != null
                ? List.copyOf(arcade.getArenas())
                : Collections.emptyList();
    }
}