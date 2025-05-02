package net.server.lands.engine.api.arcade.objects.payload;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.payload.room.RoomPayload;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
public class ArcadePayload {

    private final ArcadeType type;

    private final String id;
    private final int serverId;

    private final List<RoomPayload> payloads = new CopyOnWriteArrayList<>();
    private final List<Map> maps = new ArrayList<>();

    private final long createdAt = System.currentTimeMillis();

    public ArcadePayload(ArcadeHandler arcade, int serverId) {
        this.type = arcade.getType();

        this.id = arcade.id();
        this.serverId = serverId;

        this.maps.addAll(arcade.getMaps());

        arcade.getArenas().forEach(arena -> payloads.add(new RoomPayload(arena)));
    }

    public void update(ArcadeHandler arcade) {
        Set<String> existingArenas = arcade.getArenas().stream()
                .map(Room::id)
                .collect(Collectors.toSet());

        payloads.removeIf(payload -> !existingArenas.contains(payload.getId()));

        arcade.getArenas().forEach(arena -> {
            RoomPayload roomPayload = getPayload(arena.id());

            if (roomPayload != null) {
                roomPayload.update(arena);
            } else {
                payloads.add(new RoomPayload(arena));
            }
        });

        Engine.getArcadeData().update(this);
    }

    public List<RoomPayload> getPayloads(Predicate<RoomPayload> filter) {
        return payloads.stream().filter(filter).collect(Collectors.toList());
    }

    public RoomPayload getPayload(String id) {
        return payloads.stream()
                .filter(payload -> payload.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public RoomPayload getPayload(ArcadeRoute route) {
        return getPayloads(room -> room.getId().equalsIgnoreCase(route.getArenaId()) && room.getMap().getId() == route.getMapId())
                .stream().findFirst().orElse(null);
    }

    public int getCurrentPlayers() {
        return payloads.stream().mapToInt(RoomPayload::getCurrentPlayers).sum();
    }

    public int getCurrentPlayers(RoomType type) {
        return payloads.stream().filter(payload -> payload.getType() == type).mapToInt(RoomPayload::getCurrentPlayers).sum();
    }
}
