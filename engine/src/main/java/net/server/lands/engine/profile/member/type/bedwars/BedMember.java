package net.server.lands.engine.profile.member.type.bedwars;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.member.Member;

import java.util.UUID;

@Getter
public class BedMember extends Member {

    public BedMember(UUID id) {
        super(id);
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getBedData().update(this, field);
        }
    }
}
