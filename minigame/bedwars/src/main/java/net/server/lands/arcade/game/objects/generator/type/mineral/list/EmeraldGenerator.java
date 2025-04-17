package net.server.lands.arcade.game.objects.generator.type.mineral.list;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.generator.type.mineral.MineralGenerator;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import org.bukkit.Location;

public class EmeraldGenerator extends MineralGenerator {

    public EmeraldGenerator(int id, Arena arena) {
        super(id, arena, Mineral.EMERALD, 60);

        setMaxDrops(2);
    }

    @Override
    public void spawn() {
        Location center = getCenter();

        if (center != null)
            drop(getArena(), center);
    }
}
