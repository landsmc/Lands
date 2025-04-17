package net.server.lands.arcade.game.objects.generator.type.forge.list;

import net.server.lands.arcade.game.objects.generator.type.forge.ForgeGenerator;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.arcade.game.objects.team.Team;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class EmeraldForge extends ForgeGenerator {

    public EmeraldForge(Team team) {
        super(Mineral.EMERALD, team, TimeUnit.SECONDS.toMillis(15));

        setMaxDrops(4);
    }

    @Override
    public void spawn() {
        Location center = getCenter();

        if (center != null)
            drop(getTeam().getArena(), center);
    }
}
