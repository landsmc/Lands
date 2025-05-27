package br.lands.dev.arcade.structure.generator.objects.type.forge.list;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class GoldForge extends ForgeGenerator {

    public GoldForge(Arena arena, Team team) {
        super(BedOre.GOLD, arena, team, TimeUnit.SECONDS.toMillis(5));

        setMaxDrops(16);
    }

    @Override
    public void spawn() {
        Location center = getLocation();

        if (center != null)
            drop(getArena(), center);
    }
}
