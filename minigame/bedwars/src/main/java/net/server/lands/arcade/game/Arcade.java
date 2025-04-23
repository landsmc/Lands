package net.server.lands.arcade.game;

import net.server.lands.arcade.BedWars;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

import java.io.File;
import java.util.logging.Level;

public abstract class Arcade extends ArcadeHandler {

    private final File mapsFile;

    public Arcade(ArcadeType type, String mapSource, Integer minRooms, Integer maxRooms) {
        super(type, mapSource, minRooms, maxRooms);

        this.mapsFile = new File(BedWars.getInstance().getDataFolder().getAbsolutePath(), "/maps");
    }

    public abstract void handleSidebar(User user);

    @Override
    public boolean handle() {

        if (!loadMaps(mapsFile)) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao carregar os mapas de '" + getName() + "'!");
            return false;
        }

        return false;
    }

    @Override
    public void disable() {

    }

    @Override
    public Arena createArena(Map map, Slot slot, RoomType type) {
        return null;
    }
}
