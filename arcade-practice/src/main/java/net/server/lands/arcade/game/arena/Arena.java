package net.server.lands.arcade.game.arena;

import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import org.bukkit.entity.Player;

public class Arena extends Room {

    public Arena(int id, ArcadeHandler arcade, Map map, Slot slot) {
        super(id, arcade, map, slot);
    }

    @Override
    public void onEnter(Player player) {

    }

    @Override
    public void onQuit(Player player) {

    }
}
