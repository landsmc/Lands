package net.server.lands.engine.api.arcade.objects.room.map;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import net.server.lands.engine.api.arcade.objects.room.map.location.SignedLocation;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class Map {

    private final int id;
    private final String name;

    private final ArcadeType arcade;

    private final transient File source;
    private transient JsonObject config;

    private final transient int buildLimit;

    private Cuboid area;

    private boolean normal = true;

    private final transient List<SignedLocation> locations = new ArrayList<>();

    public Map(int id, String name, ArcadeType arcade, File source, JsonObject config, int buildLimit) {
        this.id = id;

        this.name = name;
        this.arcade = arcade;

        this.source = source;
        this.config = config;

        this.buildLimit = buildLimit;
    }

    @Override
    public boolean equals(Object mapObj) {
        if (this == mapObj) return true;
        if (mapObj == null || getClass() != mapObj.getClass()) return false;

        Map map = (Map) mapObj;

        return map.getName().equals(name) && map.getId() == id;
    }

    public SignedLocation getLocation(String name) {
        return locations.stream().filter(signed -> signed.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public Location getLocation(World world, String name) {
        if (!hasLocation(name)) return null;

        return locations.stream()
                .filter(signed -> signed.name().equalsIgnoreCase(name))
                .map(signed -> signed.synthetic().of(world))
                .findFirst()
                .orElse(null);
    }

    public boolean hasLocation(String name) {
        return locations.stream().anyMatch(signed -> signed.name().equalsIgnoreCase(name));
    }
}