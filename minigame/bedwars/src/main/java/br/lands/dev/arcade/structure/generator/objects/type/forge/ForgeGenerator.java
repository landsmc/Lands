package br.lands.dev.arcade.structure.generator.objects.type.forge;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.Generator;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;

@Getter
@Setter
public abstract class ForgeGenerator extends Generator {

    private final Arena arena;
    private final Team team;

    private long originTime, updateAt;

    private volatile boolean done = true;

    public ForgeGenerator(BedOre ore, Arena arena, Team team, long updateAt) {
        super(ore, arena.getLocation("generator_" + team.getTypeName().toLowerCase()));

        this.arena = arena;
        this.team = team;

        this.originTime = updateAt;
        this.updateAt = System.currentTimeMillis() + updateAt;
    }

    public abstract void spawn();

    @Override
    public boolean hasPendentUpdate() {
        long currentTime = System.currentTimeMillis();
        return done && updateAt > -1L && updateAt <= currentTime;
    }

    public void resetTime() {
        this.updateAt = System.currentTimeMillis() + originTime;
    }

    public void forceReset() {
        this.done = true;
        this.updateAt = System.currentTimeMillis() + originTime;
    }

    public String getIdentifier() {
        return "generator_" + getOre().name().toLowerCase() + "_" + team.getTypeName().toLowerCase() + "_" + arena.id();
    }
}