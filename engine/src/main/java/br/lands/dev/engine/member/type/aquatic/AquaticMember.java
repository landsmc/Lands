package br.lands.dev.engine.member.type.aquatic;

import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.level.LevelApi;
import br.lands.dev.engine.member.Member;
import br.lands.dev.engine.member.objects.arcade.stats.normal.NormalStats;
import br.lands.dev.engine.member.type.aquatic.objects.AquaticMetadata;
import br.lands.dev.engine.server.enums.ServerType;

import java.util.UUID;

@Getter
public class AquaticMember extends Member {

    private AquaticMetadata metadata;

    public AquaticMember(UUID id) {
        super(id);

        ArcadeType.fromServer(ServerType.AQUATIC).forEach(arcade -> {
            getArcadeStats().put(arcade, new NormalStats(arcade));
        });

        this.metadata = new AquaticMetadata();
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getAquaticData().update(this, field);
        }
    }

    // Metadata
    public void updateMetadata(AquaticMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    public int getLevel() {
        return metadata.getLevel();
    }

    public String getLevelId() {
        int level = !getProfile().isUsingFake() ? getLevel() : 0;
        return LevelApi.getDefaultLevelColor(level);
    }

    public void addLevel() {
        metadata.setLevel(getLevel() + 1);
        updateMetadata(metadata);
    }

    public int getXp() {
        return metadata.getXp();
    }

    public void setXp(int xp) {
        metadata.setXp(xp);
        updateMetadata(metadata);
    }

    public void addXp(int xp) {
        if (xp > 0) {
            int xpToAdd = getXp() + xp;

            if (xpToAdd >= getMinXpLevel()) {
                setXp(0);

                addLevel();
            } else
                setXp(xpToAdd);
        }
    }
}
