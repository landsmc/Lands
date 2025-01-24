package br.minecraft.nord.engine.proxy.service.server;

import br.minecraft.nord.engine.backend.data.list.server.ServerData;

public class ProxyServer extends ServerData {

    @Override
    public int getPort() {
        return 25565;
    }
}
