package net.server.lands.engine.profile.metadata.route;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.server.Server;

@Getter
@Setter
@Builder
public class Route {

    @Builder.Default
    private int serverPort = 25565;

    @Builder.Default
    private String definedRoute = "";

    @Builder.Default
    private long updatedAt = System.currentTimeMillis();

    public Server getServer() {
        return Engine.getServerData().of(serverPort);
    }

    public boolean hasDefinedRoute() {
        return !definedRoute.isEmpty();
    }

    public boolean hasJsonRoute() {
        return hasDefinedRoute() && definedRoute.startsWith("{") && definedRoute.endsWith("}");
    }
}
