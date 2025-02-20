package net.server.lands.engine.profile.member.type.hub;

import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.type.hub.objects.HubMetadata;

import java.util.UUID;

public class HubMember extends Member {

    private HubMetadata metadata;

    public HubMember(UUID id) {
        super(id);

        this.metadata = new HubMetadata();
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getHubData().update(this, field);
        }
    }

    // Metadata
    public void updateMetadata(HubMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }
}
