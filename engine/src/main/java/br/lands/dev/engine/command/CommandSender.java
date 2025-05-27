package br.lands.dev.engine.command;

import net.md_5.bungee.api.chat.BaseComponent;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

public interface CommandSender {

    UUID getId();

    String getName();

    void send(String... message);

    void send(BaseComponent... message);

    boolean isPlayer();

    default boolean equals(Account account) {
        return getId().equals(account.getId());
    }
}
