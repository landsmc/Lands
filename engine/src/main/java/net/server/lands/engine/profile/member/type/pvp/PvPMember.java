package net.server.lands.engine.profile.member.type.pvp;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.type.pvp.stats.DefaultStats;
import net.server.lands.engine.profile.member.type.pvp.stats.LavaStats;

import java.util.UUID;

public class PvPMember extends Member {

    public PvPMember(UUID id) {
        super(id);

        addStats(
                new DefaultStats(ArcadeType.PVP_ARENA),
                new DefaultStats(ArcadeType.PVP_FPS),
                new LavaStats()
        );
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getPvpData().update(this, field);
        }
    }
}
