package net.server.lands.arcade.structure.generator.objects.type.ore.list;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.generator.objects.type.ore.OreGenerator;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;

public class DiamondGenerator extends OreGenerator {

    public DiamondGenerator(int id, Arena arena) {
        super(id, arena, BedOre.DIAMOND, 30);

        setMaxStackSize(4);
    }

    @Override
    public void spawn() {
        drop(getArena(), getLocation());
    }
}
