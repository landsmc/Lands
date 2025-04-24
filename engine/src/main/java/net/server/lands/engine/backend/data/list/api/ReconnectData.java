package net.server.lands.engine.backend.data.list.api;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.payload.ArcadePayload;
import net.server.lands.engine.api.arcade.objects.payload.room.RoomPayload;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.reconnect.Reconnect;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class ReconnectData {

    private final String RECONNECT_KEY = "reconnect:";

    private final RedisDatabase redis;

    public void save(Reconnect reconnect) {
        redis.save(RECONNECT_KEY + reconnect.getSender(), reconnect, 60 * 3);
    }

    public Reconnect of(String arenaId, String teamId) {
        return list().stream().filter(reconnect -> {
            ArcadeRoute route = reconnect.getRoute();

            return route.getArenaId() != null && route.getArenaId().equalsIgnoreCase(arenaId)
                    && route.getTeamId() != null && route.getTeamId().equalsIgnoreCase(teamId);
        }).findFirst().orElse(null);
    }

    public Reconnect of(UUID sender) {
        /* Busca a reconexão baseando na rota, e verificando se a sala continua ativa */

        Reconnect reconnect = redis.load(RECONNECT_KEY + sender, Reconnect.class);

        if (reconnect == null) return null;

        ArcadeRoute route = reconnect.getRoute();

        ArcadePayload payload = Engine.getArcadeData().of(route.getArcade(), reconnect.getRoute().getServerId());

        if (payload == null) {
            delete(sender);
            return null;
        }

        RoomPayload room = payload.getPayload(route);

        if (room == null || !room.getState().equals(RoomState.PLAYING)) {
            delete(sender);
            return null;
        }

        return reconnect;
    }

    public void delete(UUID sender) {
        redis.delete(RECONNECT_KEY + sender);
    }

    public List<Reconnect> list() {
        return redis.loadAll(RECONNECT_KEY, Reconnect.class);
    }

}
