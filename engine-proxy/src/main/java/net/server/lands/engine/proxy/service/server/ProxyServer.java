package net.server.lands.engine.proxy.service.server;

import net.server.lands.engine.backend.data.list.server.ServerData;

public class ProxyServer extends ServerData {

    @Override
    public int getPort() {
        return 25565;
    }
}
