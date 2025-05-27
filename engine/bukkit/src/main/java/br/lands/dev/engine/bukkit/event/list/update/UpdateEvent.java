package br.lands.dev.engine.bukkit.event.list.update;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.bukkit.event.EventHandler;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;

@Getter
@RequiredArgsConstructor
public class UpdateEvent extends EventHandler {

    private final UpdateType type;

    private final long ticks;

    public boolean isType(UpdateType type) {
        return this.type.equals(type);
    }

    public int getSecond() {
        return (int) ticks / 20;
    }
}
