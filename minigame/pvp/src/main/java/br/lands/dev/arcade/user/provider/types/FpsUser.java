package br.lands.dev.arcade.user.provider.types;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.type.pvp.PvPMember;
import br.lands.dev.engine.member.type.pvp.objects.stats.asset.DefaultStatsAssets;

public class FpsUser extends User {

    public FpsUser(PvPMember member, Arena arena) {
        super(member, arena);
    }

    public ArcadeStats getStats() {
        return getMember().getStats(ArcadeType.PVP_FPS);
    }

    public int getInt(DefaultStatsAssets assets) {
        return getStats().getInt(assets.id());
    }

    public void addInt(DefaultStatsAssets assets, int value) {
        getStats().setInt(assets.id(), getInt(assets) + value);
    }

    public void removeInt(DefaultStatsAssets assets, int value) {
        getStats().setInt(assets.id(), getInt(assets) - value);
    }

}
