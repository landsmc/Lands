package br.lands.dev.engine.member.objects.arcade.level;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.api.level.LevelApi;

@Getter
@Setter
public class ArcadeLevel {

    private int level, xp;

    public String id(int level) {
        return LevelApi.getDefaultLevelColor(level);
    }

    public void addLevel() {
        this.level += 1;
    }

    public void addXp(int xp) {
        if (xp > 0)
            setXp(getXp() + xp);
    }

    public void removeXp(int xp) {
        if (xp > 0 && getXp() >= xp)
            setXp(getXp() - xp);
    }
}
