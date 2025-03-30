package net.server.lands.engine.profile.member.type.aquatic;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.server.enums.ServerType;

import java.util.UUID;

@Getter
public class AquaticMember extends Member {

    public AquaticMember(UUID id) {
        super(id);

        ArcadeType.list(arcade -> arcade.getServer() == ServerType.AQUATIC)
                .forEach(arcade -> {
                    getArcadeStats().put(arcade, new NormalStats(arcade));

                    getArcadeLevels().put(arcade.getNameNonSlot(), new ArcadeLevel());
                });
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getAquaticData().update(this, field);
        }
    }
}
