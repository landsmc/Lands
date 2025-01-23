package br.minecraft.nord.pylon.bukkit.service.server;

import br.minecraft.nord.pylon.backend.data.list.server.ServerData;
import org.bukkit.Bukkit;

public class BukkitServer extends ServerData {

    @Override
    public int getPort() {
        return Bukkit.getPort();
    }
}
