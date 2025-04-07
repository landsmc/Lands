package net.server.lands.engine.bukkit.service.event.list.player.objects;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.bukkit.service.event.EventHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

@Getter
@Setter
@RequiredArgsConstructor
public class PlayerChatEvent extends EventHandler implements Cancellable {

    private final Player sender;
    private final String message;

    private final long createdAt = System.currentTimeMillis();

    private boolean cancelled = false;
}
