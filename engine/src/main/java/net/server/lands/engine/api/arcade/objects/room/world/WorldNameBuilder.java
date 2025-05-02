package net.server.lands.engine.api.arcade.objects.room.world;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class WorldNameBuilder {

    private final String arcadeName;
    private final String mapName;

    private final int gameId;

    public String build() {
        return build(true);
    }

    public String build(boolean withId) {
        String sanitizedMapName = sanitize(mapName);

        return arcadeName.toLowerCase() + "-" + sanitizedMapName + (withId ? "-" + gameId : "");
    }

    private String sanitize(String input) {
        return input.toLowerCase().replaceAll("[^a-z0-9\\-]", "-");
    }
}