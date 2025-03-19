package net.server.lands.engine.command;

import net.md_5.bungee.api.chat.BaseComponent;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

public interface CommandSender {

    UUID getId();

    String getName();

    void send(String... message);

    void send(BaseComponent... message);

    boolean isPlayer();

    default boolean equals(Profile profile) {
        return getId().equals(profile.getId());
    }
}
