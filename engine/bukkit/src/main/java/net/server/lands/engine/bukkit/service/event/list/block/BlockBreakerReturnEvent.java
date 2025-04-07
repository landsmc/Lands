package net.server.lands.engine.bukkit.service.event.list.block;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.bukkit.util.breaker.objects.BlockBreak;
import net.server.lands.engine.bukkit.service.event.EventHandler;

@Getter
@AllArgsConstructor
public class BlockBreakerReturnEvent extends EventHandler {

    private final BlockBreak block;
}
