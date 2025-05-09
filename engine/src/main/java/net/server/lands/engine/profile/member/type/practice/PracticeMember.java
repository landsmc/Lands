package net.server.lands.engine.profile.member.type.practice;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.profile.member.type.practice.objects.PracticeMetadata;
import net.server.lands.engine.profile.member.type.practice.objects.toggle.PracticeToggle;
import net.server.lands.engine.server.enums.ServerType;

import java.util.UUID;

@Getter
public class PracticeMember extends Member {

    private PracticeMetadata metadata;

    public PracticeMember(UUID id) {
        super(id);

        this.metadata = new PracticeMetadata();

        ArcadeType.list(arcade -> arcade.getServer() == ServerType.PRACTICE)
                .forEach(arcade -> {

                    if (arcade.hasFlag(ArcadeFlag.MENU_CUSTOM))
                        getArcadeMenus().put(arcade.id(), new ArcadeMenuData(arcade));

                    if (!arcade.hasFlag(ArcadeFlag.NON_NORMAL_STATS))
                        getArcadeStats().put(arcade, new NormalStats(arcade));

                    getArcadeLevels().put(arcade.getNameNonSlot(), new ArcadeLevel());
                });
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getPracticeData().update(this, field);
        }
    }

    @Override
    public String getLevelId() {
        return LevelApi.getDefaultLevelColor(getInfoLevel());
    }

    // Metadata
    public void updateMetadata(PracticeMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    // Toggle
    public void setToggle(PracticeToggle toggle) {
        metadata.setToggle(toggle);
        updateMetadata(metadata);
    }

    public PracticeToggle getToggle() {
        return metadata.getToggle();
    }
}
