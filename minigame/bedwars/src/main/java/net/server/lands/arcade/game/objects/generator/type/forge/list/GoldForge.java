package net.server.lands.arcade.game.objects.generator.type.forge.list;

import net.server.lands.arcade.game.objects.generator.type.forge.ForgeGenerator;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.arcade.game.objects.team.Team;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class GoldForge extends ForgeGenerator {

    public GoldForge(Team team) {
        super(Mineral.GOLD, team, TimeUnit.SECONDS.toMillis(5));

        setMaxDrops(16);
    }

    @Override
    public void spawn() {
        Location center = getCenter();

        if (center != null)
            drop(getTeam().getArena(), center);
    }
}
