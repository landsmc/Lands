package net.server.lands.event.skit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.serialization.Serialization;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class Skit {

    private final String name;
    private final UUID author;

    private String data;

    private final long createdAt = System.currentTimeMillis();

    public String getAuthorName() {
        Profile profile = Engine.getProfileData().of(author);

        return profile != null ? profile.getNickname() : "...";
    }

    public void apply(Player player) {
        player.clearInventory();

        Serialization.sendInventoryToPlayerFromBase64(player, data);

        player.sendMessage("§aO kit '" + name + "' foi adicionado no seu inventário.");
    }
}
