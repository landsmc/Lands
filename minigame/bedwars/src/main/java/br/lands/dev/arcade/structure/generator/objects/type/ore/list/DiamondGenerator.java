package br.lands.dev.arcade.structure.generator.objects.type.ore.list;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.type.ore.OreGenerator;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;

public class DiamondGenerator extends OreGenerator {

    public DiamondGenerator(int id, Arena arena) {
        super(id, arena, BedOre.DIAMOND, 30);

        setMaxDrops(4);
    }

    @Override
    public void spawn() {
        drop(getArena(), getLocation());
    }
}
