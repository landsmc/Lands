package br.lands.dev.engine.member.type.practice;

import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.api.level.LevelApi;
import br.lands.dev.engine.member.Member;
import br.lands.dev.engine.member.objects.arcade.ArcadeMenuData;
import br.lands.dev.engine.member.objects.arcade.level.ArcadeLevel;
import br.lands.dev.engine.member.objects.arcade.stats.normal.NormalStats;
import br.lands.dev.engine.member.type.practice.objects.PracticeMetadata;
import br.lands.dev.engine.member.type.practice.objects.toggle.PracticeToggle;
import br.lands.dev.engine.server.enums.ServerType;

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
