package br.minecraft.nord.engine.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.server.enums.ServerFlag;
import br.minecraft.nord.engine.server.enums.ServerStyle;
import br.minecraft.nord.engine.server.enums.ServerType;
import br.minecraft.nord.engine.server.payload.ServerPayload;

@Getter
@RequiredArgsConstructor
public class Server {

    private final ServerType type;

    private final ServerPayload payload;

    @Override
    public boolean equals(Object serverObj) {
        if (this == serverObj) return true;
        if (serverObj == null || getClass() != serverObj.getClass()) return false;

        Server server = (Server) serverObj;

        return getId() == server.getId() && getType() == server.getType() && getPort() == server.getPort();
    }

    public void update() {
        Engine.getServerData().update(this);
    }

    public int getId() {
        return payload.getId();
    }

    public int getPort() {
        return payload.getPort();
    }

    public boolean isDead() {
        return payload.getHeartBeat() + 5000L < System.currentTimeMillis();
    }

    public boolean isArcade() {
        return type.isStyle(ServerStyle.ARCADE_GAMES);
    }

    public String getName() {
        return type.getName();
    }

    public String getIdentifier() {
        return type.getId() + "-id:" + getId() + "-port:" + getPort(); // proxy-id:1-port:25565
    }

    public ServerInfo getServerInfo() {
        return ProxyServer.getInstance().getServerInfo(type.getId() + (type.hasFlag(ServerFlag.MULTIPLE_SERVERS) ? "-" + getId() : ""));
    }
}
