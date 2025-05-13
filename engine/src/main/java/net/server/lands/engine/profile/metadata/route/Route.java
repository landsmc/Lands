package net.server.lands.engine.profile.metadata.route;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.server.enums.ServerType;

@Getter
@Setter
@Builder
@ToString
public class Route {

    @Builder.Default
    private final ServerType serverType = ServerType.PROXY;

    @Builder.Default
    private final int serverPort = 25565;

    @Builder.Default
    private ArcadeRoute arcade = ArcadeRoute.builder().build();

    @Builder.Default
    private final long updatedAt = System.currentTimeMillis();

    public boolean hasArcade() {
        return arcade != null && arcade.isValid();
    }
}
