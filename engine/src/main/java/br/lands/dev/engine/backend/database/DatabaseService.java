package br.lands.dev.engine.backend.database;

public interface DatabaseService {

    void handle();

    void disconnect();

    boolean isConnected();
}
