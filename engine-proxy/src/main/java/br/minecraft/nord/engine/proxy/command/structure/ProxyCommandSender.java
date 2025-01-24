package br.minecraft.nord.engine.proxy.command.structure;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.command.CommandSender;

import java.util.UUID;

@RequiredArgsConstructor
public class ProxyCommandSender implements CommandSender {

    private final net.md_5.bungee.api.CommandSender sender;

    @Override
    public UUID getId() {
        return isPlayer() ? ((ProxiedPlayer) sender).getUniqueId() : Constant.CONSOLE_ID;
    }

    @Override
    public String getName() {
        return isPlayer() ? sender.getName() : "CONSOLE";
    }

    @Override
    public void send(String... message) {
        for (String content : message)
            sender.sendMessage(TextComponent.fromLegacyText(content));
    }

    @Override
    public void send(BaseComponent... message) {
        if (!isPlayer()) {
            sender.sendMessage(TextComponent.fromLegacyText(Constant.ONLY_PLAYERS_EXECUTE_MESSAGE));
            return;
        }

        sender.sendMessage(message);
    }

    @Override
    public boolean isPlayer() {
        return sender instanceof ProxiedPlayer;
    }
}
