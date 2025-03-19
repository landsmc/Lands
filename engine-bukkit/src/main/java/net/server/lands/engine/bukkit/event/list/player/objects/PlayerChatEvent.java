package net.server.lands.engine.bukkit.event.list.player.objects;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.bukkit.event.EventHandler;
import org.bukkit.entity.Player;

@Getter
@RequiredArgsConstructor
public class PlayerChatEvent extends EventHandler {

    private final Player sender;
    private final String message;

    private final long createdAt = System.currentTimeMillis();
}
