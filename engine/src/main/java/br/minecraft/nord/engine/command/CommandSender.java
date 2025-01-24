package br.minecraft.nord.engine.command;

import net.md_5.bungee.api.chat.BaseComponent;

import java.util.UUID;

public interface CommandSender {

    UUID getId();

    String getName();

    void send(String... message);

    void send(BaseComponent... message);

    boolean isPlayer();
}
