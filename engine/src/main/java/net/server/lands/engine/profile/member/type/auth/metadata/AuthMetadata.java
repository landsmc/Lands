package net.server.lands.engine.profile.member.type.auth.metadata;

import lombok.Getter;

@Getter
public class AuthMetadata {

    private String lastPassword = "",
            password = "";

    private long updatedAt = -1;

    public void change(String password) {
        this.lastPassword = !this.password.isEmpty() ? this.password : "";
        this.password = password;

        this.updatedAt = System.currentTimeMillis();
    }
}
