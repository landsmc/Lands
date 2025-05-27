package br.lands.dev.engine.bukkit.event.list.update.type.list;

import br.lands.dev.engine.bukkit.event.list.update.UpdateEvent;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;

public class SyncUpdateEvent extends UpdateEvent {
    public SyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
