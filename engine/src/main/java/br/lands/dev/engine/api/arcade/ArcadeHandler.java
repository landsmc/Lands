package br.lands.dev.engine.api.arcade;

import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.api.arcade.objects.room.map.location.SignedLocation;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.event.IgnoreEvent;
import org.bukkit.World;
import org.bukkit.event.Listener;

import java.io.File;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;

import static br.lands.dev.engine.util.list.bukkit.MapUtil.getSignedLocation;

@Getter
@RequiredArgsConstructor
@IgnoreEvent
public abstract class ArcadeHandler implements Listener {

    private final transient AtomicInteger idCounter = new AtomicInteger();

    private final ArcadeType type;

    private final String mapSource;
    private final Integer minRooms, maxRooms;

    private final Set<Room> arenas = Collections.synchronizedSet(new HashSet<>());
    private final List<Map> maps = Collections.synchronizedList(new ArrayList<>());

    public abstract boolean handle();

    public abstract void disable();

    public String getName() {
        return type.getOnlyName();
    }

    public boolean hasFlag(ArcadeFlag flag) {
        return getType().hasFlag(flag);
    }

    // Arena
    public Room matchMaking(UUID sender, ArcadeRoute route) {
        return null;
    }

    public Room createArena(Map map, Slot slot, RoomType type) {
        return null;
    }

    public Room createArena(ArcadeRoute route) {
        return null;
    }

    public String id() {
        return type.getServer().getName().toLowerCase() + "-" + type.name().toLowerCase() + "-" + type.getSlot().name().toLowerCase();
    }

    public boolean isArena(World world) {
        return arenas.stream().anyMatch(room -> room.getWorld() != null && room.getWorld().equals(world) && room.getArcade().getType().equals(type));
    }

    public Room getArena(int roomId) {
        return arenas.stream().filter(room -> room.getId() == roomId).findFirst().orElse(null);
    }

    public Room getArena(World world) {
        return arenas.stream().filter(room -> room.getWorld().equals(world) && room.getArcade().getType().equals(type)).findFirst().orElse(null);
    }

    public Room getArena(ArcadeRoute route) {
        return arenas.stream()
                //.filter(arena -> arena.id().equalsIgnoreCase(route.getArenaId()) && arena.getPlayers().size() < arena.getMaxPlayers() && arena.getSlot() == route.getSlot() && arena.getMap().getId() == route.getMapId())
                .filter(arena -> {
                    if (!arena.getState().equals(RoomState.WAITING) && !arena.getState().equals(RoomState.STARTING)) return false;

                    if (!arena.id().equalsIgnoreCase(route.getArenaId())) {
                        System.out.println(arena.getArcade().getType().name() + ":ID -> " + arena.getId() + " != " + route.getArenaId());
                        return false;
                    }

                    if (route.hasMap()) {
                        if (arena.getMap().getId() != route.getMapId()) {
                            System.out.println(arena.getArcade().getType().name() + ":MAP -> " + arena.getMap().getId() + " != " + route.getMapId());
                            return false;
                        }
                    }

                    if (arena.getSlot() != route.getSlot()) {
                        System.out.println(arena.getArcade().getType().name() + ":SLOT -> " + arena.getSlot() + " != " + route.getSlot());
                        return false;
                    }

                    if (arena.getPlayers().size() >= arena.getMaxPlayers()) {
                        System.out.println(arena.getArcade().getType().name() + ":MAXPLAYERS -> " + arena.getPlayers().size() + " >= " + arena.getMaxPlayers());
                        return false;
                    }

                    return true;
                })
                .max((o1, o2) -> {
                    if (o1.getPlayers().size() == o2.getPlayers().size())
                        return Integer.compare(o1.getId(), o2.getId());

                    return Integer.compare(o1.getPlayers().size(), o2.getPlayers().size());
                })
                .stream()
                .findFirst()
                .orElse(null);
    }

    // Map
    public boolean loadMaps(File mapsFile) {
        File mapDirectory = new File(mapsFile, getMapSource().toLowerCase());

        if (!mapDirectory.isDirectory()) {
            Engine.getLogger().warning("O arquivo " + mapDirectory.getName() + " não é uma pasta.");
            return false;
        }

        File[] maps = mapDirectory.listFiles();

        if (maps == null || maps.length == 0) {
            Engine.getLogger().warning("Nenhum mapa de " + getName() + " foi encontrado.");
            return false;
        }

        for (int index = 0; index < maps.length; index++) {
            File mapFile = maps[index];

            Engine.getLogger().info("[" + (index + 1) + "/" + maps.length + "] Iniciando mapa " + mapFile.getName() + "...");

            try {
                File config = new File(mapFile, "config.json");

                if (!config.exists()) {
                    Engine.getLogger().info("[" + (index + 1) + "/" + maps.length + "] A configuração do mapa " + mapFile.getName() + " não foi encontrada!");
                    continue;
                }

                JsonObject json = Engine.getParser().parse(new FileReader(config)).getAsJsonObject();

                String name = json.get("name").getAsString();
                int buildLimit = json.get("build_limit").getAsInt();

                Map map = new Map(index + 1, name, type, mapFile, json, buildLimit);

                JsonArray locations = json.get("locations").getAsJsonArray();

                for (JsonElement location : locations) {
                    SignedLocation signed = getSignedLocation(location);

                    map.getLocations().add(signed);
                }

                SignedLocation pos_1 = map.getLocation("map_limit_pos1"),
                        pos_2 = map.getLocation("map_limit_pos2");

                if (pos_1 != null && pos_2 != null)
                    map.setArea(new Cuboid(pos_1.synthetic(), pos_2.synthetic()));

                if (json.has("normal")) {
                    boolean normal = json.get("normal").getAsBoolean();

                    map.setNormal(normal);
                }

                getMaps().add(map);

                Engine.getLogger().info("[" + getName() + "/" + map.getId() + "/" + maps.length + "] Mapa " + map.getName() + " iniciado.");
            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "Não foi possível carregar o mapa...", e);
                return false;
            }
        }

        return true;
    }

    public Map getMap(int mapId) {
        return maps.stream().filter(map -> map.getId() == mapId).findFirst().orElse(null);
    }

    public Map getRandomMap() {
        return maps.get(Engine.getRandom().nextInt(maps.size()));
    }

}
