package net.server.lands.engine.profile.member.type.aquatic;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.profile.member.type.aquatic.objects.AquaticMetadata;
import net.server.lands.engine.server.enums.ServerType;

import java.util.UUID;

@Getter
public class AquaticMember extends Member {

    private AquaticMetadata metadata;

    public AquaticMember(UUID id) {
        super(id);

        ArcadeType.fromServer(ServerType.AQUATIC).forEach(arcade -> {
            System.out.println("Arcade to add: " + arcade.getName());
            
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
