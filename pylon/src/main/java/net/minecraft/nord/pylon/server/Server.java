package net.minecraft.nord.pylon.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.server.enums.ServerFlag;
import net.minecraft.nord.pylon.server.enums.ServerStyle;
import net.minecraft.nord.pylon.server.enums.ServerType;
import net.minecraft.nord.pylon.server.payload.ServerPayload;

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
        Pylon.getServerData().update(this);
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
