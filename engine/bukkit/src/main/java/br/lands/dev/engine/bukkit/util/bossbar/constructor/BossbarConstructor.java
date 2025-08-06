package br.lands.dev.engine.bukkit.util.bossbar.constructor;

import net.minecraft.server.v1_8_R3.DataWatcher;
import net.minecraft.server.v1_8_R3.Packet;
import org.bukkit.Location;

public interface BossbarConstructor {

    String getMessage();

    BossbarConstructor setMessage(String message);

    float getPercentage();

    BossbarConstructor setPercentage(float percentage);

    Packet getSpawnPacket();

    Packet getDespawnPacket();

    Packet getMetaPacket(DataWatcher watcher);

    Packet getTeleportPacket(Location location);

    DataWatcher getWatcher();
}
