package br.lands.dev.arcade.structure.generator.objects.type.ore.list;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.type.ore.OreGenerator;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;

public class EmeraldGenerator extends OreGenerator {

    public EmeraldGenerator(int id, Arena arena) {
        super(id, arena, BedOre.EMERALD, 60);

        setMaxDrops(2);
    }

    @Override
    public void spawn() {
        drop(getArena(), getLocation());
    }
}
