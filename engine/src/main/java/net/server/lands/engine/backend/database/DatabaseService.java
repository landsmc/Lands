package net.server.lands.engine.backend.database;

public interface DatabaseService {

    void handle();

    void disconnect();

    boolean isConnected();
}
