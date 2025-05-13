package net.server.lands.engine.server.payload;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@RequiredArgsConstructor
public class ServerPayload {

    private final int id, port;

    private int currentPlayers;
    private final int maxPlayers;

    private long heartBeat = System.currentTimeMillis();
    private final long startedAt = System.currentTimeMillis();

    private final Map<String, Object> properties = new HashMap<>();

    public boolean isFull() {
        return currentPlayers >= maxPlayers;
    }
}
