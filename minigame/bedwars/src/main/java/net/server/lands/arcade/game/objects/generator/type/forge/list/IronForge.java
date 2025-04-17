package net.server.lands.arcade.game.objects.generator.type.forge.list;

import net.server.lands.arcade.BedWars;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.generator.stage.Stage;
import net.server.lands.arcade.game.objects.generator.type.forge.ForgeGenerator;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.arcade.game.objects.team.Team;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.TimeUnit;

public class IronForge extends ForgeGenerator {

    public IronForge(Team team) {
        super(Mineral.IRON, team, TimeUnit.MILLISECONDS.toMillis(1500));

        setMaxDrops(48);
    }

    @Override
    public void spawn() {
        Arena arena = getTeam().getArena();

        Location center = getCenter();

        if (center != null) {

            Location[] relatives = Cuboid.getRelativeLocations(center);

            Stage stage = getStage();

            switch (getTeam().getArena().getSlot()) {
                case DUO -> {

                    drop(arena, relatives[0], relatives[1]);

                    Engine.getService().runTask(() -> drop(arena, relatives[2], relatives[3]), 15);
                }

                case TRIO -> {

                    drop(arena, relatives[1], relatives[2], relatives[3]);

                    Engine.getService().runTask(() -> drop(arena, relatives[0]), 15);
                }

                case QUARTET -> drop(arena, relatives);

                default -> {
                    if (stage != Stage.NONE) {

                        drop(arena, relatives[1], relatives[2]);

                        Engine.getService().runTask(() -> drop(arena, relatives[3], relatives[0]), 15);
                    } else
                        sequential(relatives);
                }
            }
        }
    }

    protected void sequential(Location... locations) {
        setDone(false);

        Arena arena = getTeam().getArena();

        new BukkitRunnable() {
            int id = 0;

            @Override
            public void run() {
                if (id >= locations.length) {
                    cancel();

                    setDone(true);
                    return;
                }

                drop(arena, locations[id++]);
            }
        }.runTaskTimer(BedWars.getInstance(), 0, 14);
    }
}
