package br.lands.dev.engine.bukkit.event.list.block;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.bukkit.util.breaker.objects.BlockBreak;
import br.lands.dev.engine.bukkit.event.EventHandler;

@Getter
@AllArgsConstructor
public class BlockBreakerReturnEvent extends EventHandler {

    private final BlockBreak block;
}
