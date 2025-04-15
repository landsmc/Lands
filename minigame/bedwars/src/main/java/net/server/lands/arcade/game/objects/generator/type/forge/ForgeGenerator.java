package net.server.lands.arcade.game.objects.generator.type.forge;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.objects.generator.Generator;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.arcade.game.objects.team.Team;

@Getter
@Setter
public abstract class ForgeGenerator extends Generator {

    private final Team team;

    private long timeToSpawn, updateAt;
    private boolean done;

    public ForgeGenerator(Mineral mineral, Team team, long timeToSpawn) {
        super(mineral, team.getGeneratorLocation());

        this.team = team;

        this.timeToSpawn = timeToSpawn;
        this.updateAt = System.currentTimeMillis() + timeToSpawn;
    }

    public abstract void spawn();

    @Override
    public boolean canDrop() {
        return !done && updateAt > -1L && updateAt <= System.currentTimeMillis();
    }

    public void reset() {
        this.updateAt = System.currentTimeMillis() + timeToSpawn;
    }
}
