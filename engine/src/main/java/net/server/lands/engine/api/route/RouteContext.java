package net.server.lands.engine.api.route;

import net.server.lands.engine.Engine;
import com.google.gson.JsonObject;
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

    public JsonObject getRoute() {
        return Engine.getGson().fromJson(definedRoute, JsonObject.class);
    }
}
