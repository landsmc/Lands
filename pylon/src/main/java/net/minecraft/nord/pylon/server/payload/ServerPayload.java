package net.minecraft.nord.pylon.server.payload;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ServerPayload {

    private final int id, port;

    private int currentPlayers;
    private final int maxPlayers;

    private long heartBeat = System.currentTimeMillis();
    private final long startedAt = System.currentTimeMillis();

    public boolean isFull() {
        return currentPlayers >= maxPlayers;
    }
}
