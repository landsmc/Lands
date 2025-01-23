package br.minecraft.nord.pylon.profile.metadata.route;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import br.minecraft.nord.pylon.Pylon;
import br.minecraft.nord.pylon.server.Server;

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
        return Pylon.getServerData().of(serverPort);
    }

    public boolean hasDefinedRoute() {
        return !definedRoute.isEmpty();
    }
}
