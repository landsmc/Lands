package br.minecraft.nord.pylon.backend.database;

public interface DatabaseService {

    void handle();

    void disconnect();

    boolean isConnected();
}
