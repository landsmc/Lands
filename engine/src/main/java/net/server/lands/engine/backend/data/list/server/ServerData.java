package net.server.lands.engine.backend.data.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.server.payload.ServerPayload;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static net.server.lands.engine.util.Util.sum;

public abstract class ServerData {

    private static final String REDIS_SERVER_KEY = "server:";

    public abstract int getPort();

    public void handle(int maxPlayers) {
        ServerType type = Engine.getServerType();

        // Evitar criar servidores com a mesma porta e tipo
        if (of(getPort()) != null && of(getPort()).getType().equals(type)) return;

        int id = getServerList(server -> server.getType().equals(type)).size() + 1; // Example: 0 servers -> 0 + 1 = 1 possible ID

        Server server = new Server(type, new ServerPayload(id, getPort(), maxPlayers));

        Engine.setServerId(id);
        Engine.setServerPort(getPort());

        Engine.getRedis().save(REDIS_SERVER_KEY + server.getIdentifier(), server);
    }

    public void stop() {
        Server server = local();

        if (server != null)
            Engine.getRedis().delete(REDIS_SERVER_KEY + server.getIdentifier());
        else
            Engine.getLogger().info("[Server] Não foi possível encerrar o servidor. Servidor não encontrado!");
    }

    public void update(Server server) {
        CompletableFuture.runAsync(() -> Engine.getRedis().update(REDIS_SERVER_KEY + server.getIdentifier(), server));
    }

    public void updatePlayerList(int players) {
        Server server = local();

        if (server != null) {
            ServerPayload payload = server.getPayload();

            payload.setHeartBeat(System.currentTimeMillis());
            payload.setCurrentPlayers(players);

            this.update(server);
        }
    }

    public List<Server> getServerList() {
        return Engine.getRedis().loadAll(REDIS_SERVER_KEY, Server.class);
    }

    public List<Server> getServerList(Predicate<Server> predicate) {
        return getServerList().stream().filter(predicate).collect(Collectors.toList());
    }

    public Server of(Predicate<Server> predicate) {
        return getServerList(predicate).stream().findFirst().orElse(null);
    }

    public Server of(int port) {
        return of(server -> server.getPort() == port);
    }

    public Server of(ServerType serverType) {
        List<Server> serverList = getServerList(server -> server.getType().equals(serverType));

        Optional<Server> bestServer = serverList.stream().filter(server -> !server.getPayload().isFull() && !server.isDead()).findFirst();

        return bestServer.orElse(null);
    }

    public Server of(String identifier) {
        return of(server -> server.getIdentifier().equalsIgnoreCase(identifier));
    }

    public Server fromNameOrId(String nameOrId) {
        return of(server -> server.getNameAndId().equalsIgnoreCase(nameOrId));
    }

    public Server local() {
        return of(getPort());
    }

    public int getOnlinePlayers() {
        return getOnlinePlayers(ServerType.PROXY);
    }

    public int getOnlinePlayers(ServerType... serverTypes) {
        List<ServerType> list = Arrays.asList(serverTypes);

        return sum(getServerList(server -> server.getPayload() != null && list.contains(server.getType()))
                .stream()
                .map(server -> server.getPayload().getCurrentPlayers())
                .collect(Collectors.toList()));
    }
}
