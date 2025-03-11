package net.server.lands.engine.profile.member.type.practice;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.profile.member.type.practice.objects.PracticeMetadata;
import net.server.lands.engine.server.enums.ServerType;

import java.util.UUID;

@Getter
public class PracticeMember extends Member {

    private PracticeMetadata metadata;

    public PracticeMember(UUID id) {
        super(id);

        this.metadata = new PracticeMetadata();

        ArcadeType.list(arcade -> arcade.getServer() == ServerType.PRACTICE && !arcade.hasFlag(ArcadeFlag.NON_NORMAL_STATS))
                .forEach(arcade -> getArcadeStats().put(arcade, new NormalStats(arcade)));
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getPracticeData().update(this, field);
        }
    }

    // Metadata
    public void updateMetadata(PracticeMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }
}
