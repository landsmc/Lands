package net.server.lands.engine.backend.data.list.api;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.payload.ArcadePayload;
import net.server.lands.engine.api.arcade.objects.payload.room.RoomPayload;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.server.enums.ServerType;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ArcadeData {

    private final RedisDatabase redis;

    private final String ARCADE_PAYLOAD_KEY = "arcade_payload:";

    public void save(ArcadeHandler arcade) {
        redis.save(ARCADE_PAYLOAD_KEY + arcade.id(), new ArcadePayload(arcade, Engine.getServerId()));
    }

    public void remove(ArcadeType arcade) {
        list(p -> p.getType().equals(arcade))
                .stream()
                .findFirst()
                .ifPresent(payload -> redis.delete(ARCADE_PAYLOAD_KEY + payload.getId()));
    }

    public void clear(ServerType server) {
        list(payload -> payload.getType().getServer().equals(server))
                .forEach(payload -> remove(payload.getType()));
    }

    public ArcadePayload of(ArcadeType arcade, int serverId) {
        return list(payload -> payload.getType().equals(arcade) && payload.getServerId() == serverId).stream().findFirst().orElse(null);
    }

    public ArcadePayload fromType(ArcadeType arcade) {
        return redis.load(ARCADE_PAYLOAD_KEY + arcade.id(), ArcadePayload.class);
    }

    public List<ArcadePayload> getPayloads(ArcadeType arcade) {
        return list(payload -> payload.getType().getName().equalsIgnoreCase(arcade.getName()));
    }

    public void update(ArcadePayload payload) {
        redis.update(ARCADE_PAYLOAD_KEY + payload.getType().id(), payload);
    }

    public int getCurrentPlayers(ArcadeType... arcades) {
        return getCurrentPlayers(RoomType.CASUAL, arcades);
    }

    public int getCurrentPlayers(RoomType type, ServerType server) {
        int currentPlayers = 0;

        for (ArcadePayload payload : list(payload -> payload.getType().getServer().equals(server))) {

            if (payload != null)
                currentPlayers += payload.getCurrentPlayers(type);
        }

        return currentPlayers;
    }

    public int getCurrentPlayers(RoomType type, ArcadeType... arcades) {
        int currentPlayers = 0;

        for (ArcadeType arcade : arcades) {
            ArcadePayload payload = fromType(arcade);

            if (payload != null)
                currentPlayers += payload.getCurrentPlayers(type);
        }

        return currentPlayers;
    }


    public int getCurrentPlayers(ArcadeType arcade) {
        int totalPlayers = 0;

        List<ArcadePayload> payloads = getPayloads(arcade);

        for (ArcadePayload payload : payloads)
            totalPlayers += payload.getCurrentPlayers();

        return totalPlayers;
    }

    public int getCurrentPlayers(ArcadeType arcade, RoomType type) {
        int totalPlayers = 0;

        List<ArcadePayload> payloads = getPayloads(arcade);

        for (ArcadePayload payload : payloads)
            totalPlayers += payload.getCurrentPlayers(type);

        return totalPlayers;
    }

    /**
     * Pegar a quantidade atual de jogadores em determinados jogos com um tipo de slot específico.
     * <p>
     * Ex: Quantidade de jogadores atuais do DUELS_BOXING com o Slot SOLO
     *
     * @param slot    Slot das arenas
     * @param arcades Jogos para busca
     * @return Quantidade atual de jogadores em determinados jogos com slot específico.
     */
    public int getCurrentPlayers(Slot slot, ArcadeType... arcades) {
        int currentPlayers = 0;

        for (ArcadeType arcade : arcades) {
            ArcadePayload payload = fromType(arcade);

            if (payload == null || payload.getPayloads().isEmpty())
                continue;

            List<RoomPayload> arenasWithSlot = payload.getPayloads(arena ->
                    arena != null && arena.getSlot().equals(slot)
            );

            currentPlayers += arenasWithSlot.stream().mapToInt(RoomPayload::getCurrentPlayers).sum();
        }

        return currentPlayers;
    }

    public List<ArcadePayload> list() {
        return redis.loadAll(ARCADE_PAYLOAD_KEY, ArcadePayload.class);
    }

    public List<ArcadePayload> list(Predicate<ArcadePayload> predicate) {
        return list().stream().filter(predicate).collect(Collectors.toList());
    }
}