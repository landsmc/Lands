package net.server.lands.engine.backend.data.list.server;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.profile.metadata.route.Route;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class RouteData {

    private final RedisDatabase redis;

    private final String ROUTE_KEY = "route_search:";

    public void save(UUID sender, Route route) {
        delete(sender);

        redis.save(ROUTE_KEY + sender, route, 5);
    }

    public void delete(UUID sender) {
        redis.delete(ROUTE_KEY + sender);
    }

    public Route get(UUID sender) {
        return redis.load(ROUTE_KEY + sender, Route.class);
    }

    public List<Route> list() {
        return redis.loadAll(ROUTE_KEY, Route.class);
    }
}
