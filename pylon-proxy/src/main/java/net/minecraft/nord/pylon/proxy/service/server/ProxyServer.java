package net.minecraft.nord.pylon.proxy.service.server;

import net.minecraft.nord.pylon.backend.data.list.server.ServerData;

public class ProxyServer extends ServerData {

    @Override
    public int getPort() {
        return 25565;
    }
}
