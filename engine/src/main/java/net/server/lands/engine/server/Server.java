package net.server.lands.engine.server;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.server.enums.ServerFlag;
import net.server.lands.engine.server.enums.ServerStyle;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.server.payload.ServerPayload;
import net.server.lands.engine.server.whitelist.ServerWhitelist;

import java.util.Set;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Server {

    private final ServerType type;

    private final ServerPayload payload;
    private final ServerWhitelist whitelist = new ServerWhitelist();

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

    public boolean isAllowSoup() {
        return isArcade() || isType(ServerType.EVENT);
    }

    public boolean isType(ServerType type) {
        return this.type == type;
    }

    public String getName() {
        return type.getName();
    }

    public String getIdentifier() {
        return type.getId() + "-id:" + getId() + "-port:" + getPort(); // proxy-id:1-port:25565
    }

    public String getNameAndId() {
        return type.getId() + (type.hasFlag(ServerFlag.MULTIPLE_SERVERS) ? "-" + getId() : ""); // proxy, practice-1, ...
    }

    public ServerInfo getServerInfo() {
        return ProxyServer.getInstance().getServerInfo(type.getId() + (type.hasFlag(ServerFlag.MULTIPLE_SERVERS) ? "-" + getId() : ""));
    }

    public void setWhitelist(boolean enabled, Set<String> players, Set<GroupType> groups) {
        whitelist.setEnabled(enabled);

        whitelist.getPlayers().addAll(players);
        whitelist.getGroups().addAll(groups);

        update();
    }

    public boolean isWhitelistAndUnlist(UUID sender) {
        if (!whitelist.isEnabled()) return false;

        Profile profile = Engine.getProfileController().of(sender);

        if (profile == null) return false;

        return whitelist.hasPlayer(profile.getName()) || whitelist.hasGroup(profile.getGroup().getType());
    }

    public void writeProperty(String key, Object value) {
        payload.getProperties().put(key.toLowerCase(), value);
        update();
    }

    public Object readProperty(String key) {
        return payload.getProperties().get(key.toLowerCase());
    }

    public boolean hasProperty(String key) {
        return payload.getProperties().containsKey(key.toLowerCase());
    }

    public void removeProperty(String key) {
        payload.getProperties().remove(key.toLowerCase());
        update();
    }
}
