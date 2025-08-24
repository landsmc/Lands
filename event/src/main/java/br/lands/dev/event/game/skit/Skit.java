package br.lands.dev.event.game.skit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.list.serialization.Serialization;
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
        Account account = Engine.getAccountData().of(author);

        return account != null ? account.getNickname() : "...";
    }

    public void apply(Player player) {
        player.clearInventory();

        Serialization.sendInventoryToPlayerFromBase64(player, data);

        player.sendMessage("§aO kit '" + name + "' foi adicionado no seu inventário.");
    }
}
