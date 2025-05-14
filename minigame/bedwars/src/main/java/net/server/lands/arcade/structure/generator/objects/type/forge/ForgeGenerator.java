package net.server.lands.arcade.structure.generator.objects.type.forge;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.generator.Generator;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;

@Getter
@Setter
public abstract class ForgeGenerator extends Generator {

    private final Arena arena;
    private final Team team;

    private long originTime, updateAt;

    private boolean done = true;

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
        return done && updateAt > -1L && updateAt <= System.currentTimeMillis();
    }

    public void resetTime() {
        this.updateAt = System.currentTimeMillis() + originTime;
    }

    public String getIdentifier() {
        return "generator_" + getOre().name().toLowerCase() + "_" + team.getTypeName().toLowerCase() + "_" + arena.id();
    }
}
