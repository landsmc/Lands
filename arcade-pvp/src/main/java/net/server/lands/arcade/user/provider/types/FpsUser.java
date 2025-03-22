package net.server.lands.arcade.user.provider.types;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.member.type.pvp.stats.DefaultStats;
import net.server.lands.engine.profile.member.type.pvp.stats.asset.DefaultStatsAssets;

public class FpsUser extends User {

    public FpsUser(PvPMember member, Arena arena) {
        super(member, arena);
    }

    public DefaultStats getStats() {
        return (DefaultStats) getMember().getStats(ArcadeType.PVP_FPS);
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
