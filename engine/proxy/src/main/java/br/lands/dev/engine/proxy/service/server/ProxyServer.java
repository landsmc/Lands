package br.lands.dev.engine.proxy.service.server;

import br.lands.dev.engine.backend.data.list.server.ServerData;

public class ProxyServer extends ServerData {

    @Override
    public int getPort() {
        return 25898;
    }
}
