package br.lands.dev.engine.server.whitelist;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.account.metadata.group.type.GroupType;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class ServerWhitelist {

    private boolean enabled = false;

    private final Set<String> players = new HashSet<>();
    private final Set<GroupType> groups = new HashSet<>();

    public boolean hasPlayer(String name) {
        return players.stream().anyMatch(player -> player.equalsIgnoreCase(name));
    }

    public boolean hasGroup(GroupType group) {
        return groups.stream().anyMatch(type -> group.ordinal() >= type.ordinal());
    }
}
