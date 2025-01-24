package br.minecraft.nord.engine.backend.database;

public interface DatabaseService {

    void handle();

    void disconnect();

    boolean isConnected();
}
