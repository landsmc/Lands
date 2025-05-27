package br.lands.dev.arcade.structure.generator.objects.type.forge.list;

import br.lands.dev.arcade.BedWars;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.level.GeneratorLevel;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.TimeUnit;

public class IronForge extends ForgeGenerator {

    public IronForge(Arena arena, Team team) {
        super(BedOre.IRON, arena, team, TimeUnit.SECONDS.toMillis(2) + TimeUnit.MILLISECONDS.toMillis(500));

        setMaxDrops(48);
    }

    @Override
    public void spawn() {
        Location center = getLocation();

        if (center != null) {
            Location[] relatives = Cuboid.getRelativeLocations(center);

            GeneratorLevel level = getLevel();

            switch (getArena().getSlot()) {
                case DUO: {
                    Location[] twoLocations = {relatives[0], relatives[1]};

                    drop(getArena(), twoLocations);

                    Engine.getExecutor().runTask(() -> drop(getArena(), relatives[2], relatives[3]), 15);
                    break;
                }
                case TRIO: {
                    Location[] threeLocations = {relatives[1], relatives[2], relatives[3]};

                    drop(getArena(), threeLocations);

                    Engine.getExecutor().runTask(() -> drop(getArena(), relatives[0]), 15);
                    break;
                }
                case QUARTET: {
                    drop(getArena(), relatives);
                    break;
                }
                default: {
                    if (!level.equals(GeneratorLevel.NONE)) {
                        // Definindo localizações específicas para nível ONE
                        Location[] primarySpawn = {relatives[1], relatives[2]},
                                secondarySpawn = {relatives[3], relatives[0]};

                        drop(getArena(), primarySpawn);

                        Engine.getExecutor().runTask(() -> drop(getArena(), secondarySpawn), 15);
                    } else
                        sequentialDrops(relatives);
                    break;
                }
            }
        }
    }

    public void sequentialDrops(Location... locations) {
        setDone(false);

        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                if (index >= locations.length) {
                    setDone(true);
                    cancel();
                    return;
                }

                drop(getArena(), locations[index]);
                index++;
            }
        }.runTaskTimer(BedWars.getInstance(), 0, 14); // Intervalo de 15 ticks entre drops
    }
}
