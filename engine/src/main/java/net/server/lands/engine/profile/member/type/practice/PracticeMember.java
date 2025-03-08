package net.server.lands.engine.profile.member.type.practice;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.type.practice.objects.PracticeMetadata;

import java.util.UUID;

@Getter
public class PracticeMember extends Member {

    private PracticeMetadata metadata;

    public PracticeMember(UUID id) {
        super(id);

        this.metadata = new PracticeMetadata();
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
