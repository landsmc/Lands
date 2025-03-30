package net.server.lands.arcade.user.provider.types;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.asset.DefaultStatsAssets;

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
