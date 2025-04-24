package net.server.lands.engine.api.reconnect;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class Reconnect {

    private final UUID sender;
    private final ArcadeRoute route;

    public String getTeamId() {
        return route.getTeamId();
    }
}
