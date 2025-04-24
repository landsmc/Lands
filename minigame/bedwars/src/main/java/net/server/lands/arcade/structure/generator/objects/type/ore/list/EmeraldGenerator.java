package net.server.lands.arcade.structure.generator.objects.type.ore.list;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.generator.objects.type.ore.OreGenerator;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;

public class EmeraldGenerator extends OreGenerator {

    public EmeraldGenerator(int id, Arena arena) {
        super(id, arena, BedOre.EMERALD, 60);

        setMaxStackSize(2);
    }

    @Override
    public void spawn() {
        drop(getArena(), getLocation());
    }
}
