package br.lands.dev.hub.host.assets;

import br.lands.dev.hub.host.Host;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;

@Getter
public class HostInfo {

    private final int id;

    @Setter
    private int playerCount, maxPlayers;

    public HostInfo(Host host) {
        this.id = host.getId();

        this.playerCount = host.getPlayingUsers().size();
        this.maxPlayers = host.getMaxPlayers();
    }

    private final int bukkitPort = Bukkit.getPort();
}