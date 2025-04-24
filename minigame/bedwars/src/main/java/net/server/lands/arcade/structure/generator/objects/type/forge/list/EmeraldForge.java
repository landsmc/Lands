package net.server.lands.arcade.structure.generator.objects.type.forge.list;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class EmeraldForge extends ForgeGenerator {

    public EmeraldForge(Arena arena, Team team) {
        super(BedOre.EMERALD, arena, team, TimeUnit.SECONDS.toMillis(15));

        setMaxStackSize(4);
    }

    @Override
    public void spawn() {
        Location center = getLocation();

        if (center != null)
            drop(getArena(), center);
    }

}
