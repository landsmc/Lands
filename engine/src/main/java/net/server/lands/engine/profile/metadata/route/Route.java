package net.server.lands.engine.profile.metadata.route;

import lombok.Builder;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.server.enums.ServerType;

@Getter
@Builder
public class Route {

    @Builder.Default
    private final ServerType serverType = ServerType.PROXY;

    @Builder.Default
    private final int serverPort = 25565;

    @Builder.Default
    private final ArcadeRoute arcade = ArcadeRoute.builder().build();

    @Builder.Default
    private final long updatedAt = System.currentTimeMillis();

    public boolean inArcade() {
        return arcade != null && arcade.isValid();
    }
}
