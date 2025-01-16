package net.minecraft.nord.pylon;

import java.util.UUID;

public interface Service {

    <T> T fetchPlayer(Class<T> playerClass, UUID id);

    <T> T fetchPlayer(Class<T> playerClass, String name);
}
