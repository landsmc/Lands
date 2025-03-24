package net.server.lands.engine.profile.member.type.auth;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.type.auth.metadata.AuthMetadata;

import java.util.UUID;

@Getter
public class AuthMember extends Member {

    private AuthMetadata metadata;

    public AuthMember(UUID id) {
        super(id);

        this.metadata = new AuthMetadata();
    }

    @Override
    public void save(String... fields) {
        for (String field : fields)
            Engine.getAuthData().update(this, field);
    }

    // Metadata
    public void updateMetadata(AuthMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    public void setPassword(String password) {
        metadata.change(password);
        updateMetadata(metadata);
    }

    public String getPassword() {
        return metadata.getPassword();
    }

    public boolean hasRegistration() {
        return !metadata.getPassword().isEmpty();
    }
}
