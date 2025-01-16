package net.minecraft.nord.pylon.backend.database;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DatabaseCredentials {

    private final String host, user, database, password;
    private final int port;
}
