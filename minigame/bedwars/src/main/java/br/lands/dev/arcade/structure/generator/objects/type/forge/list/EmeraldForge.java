package br.lands.dev.arcade.structure.generator.objects.type.forge.list;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class EmeraldForge extends ForgeGenerator {

    public EmeraldForge(Arena arena, Team team) {
        super(BedOre.EMERALD, arena, team, TimeUnit.SECONDS.toMillis(15));

        setMaxDrops(4);
    }

    @Override
    public void spawn() {
        Location center = getLocation();

        if (center != null)
            drop(getArena(), center);
    }

}
