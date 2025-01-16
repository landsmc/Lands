package net.minecraft.nord.pylon.backend.database;

public interface DatabaseService {

    void handle();

    void disconnect();

    boolean isConnected();
}
