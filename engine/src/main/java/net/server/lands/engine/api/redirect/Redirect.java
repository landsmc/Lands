package net.server.lands.engine.api.redirect;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class Redirect {
    private final UUID sender, receiver;
}
