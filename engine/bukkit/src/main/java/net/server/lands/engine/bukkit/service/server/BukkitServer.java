package net.server.lands.engine.bukkit.service.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.data.list.server.ServerData;
import org.bukkit.Bukkit;

public class BukkitServer extends ServerData {

    public BukkitServer() {
        String[] version = Bukkit.getBukkitVersion().split("-")[0].split("\\.");

        int major = Integer.parseInt(version[0]);
        int minor = Integer.parseInt(version[1]);

        Engine.setBukkitVersion(major * 1000 + minor);
    }

    @Override
    public int getPort() {
        return Bukkit.getPort();
    }
}
