package net.server.lands.arcade.game.objects.generator.type.forge.list;

import net.server.lands.arcade.game.objects.generator.type.forge.ForgeGenerator;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.arcade.game.objects.team.Team;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class IronForge extends ForgeGenerator {

    public IronForge(Team team) {
        super(Mineral.IRON, team, TimeUnit.MILLISECONDS.toMillis(1500));

        setMaxDrops(48);
    }

    @Override
    public void spawn() {

        Location center = getCenter();

        if (center != null) {

            Location[] relatives = Cuboid.getRelativeLocations(center);

            switch (getTeam().getArena().getSlot()) {
                case DUO -> {

                }

                case TRIO -> {

                }

                case QUARTET -> {

                }

                default -> {

                }
            }
        }
    }
}
