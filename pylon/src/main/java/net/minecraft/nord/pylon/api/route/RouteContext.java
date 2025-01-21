package net.minecraft.nord.pylon.api.route;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class RouteContext {

    private final UUID sender;
    private final String definedRoute;

    public boolean isValid() {
        return sender != null && definedRoute != null && !definedRoute.isEmpty();
    }
}
