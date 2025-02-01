package net.server.lands.engine.bukkit.event.list.update.type.list;

import net.server.lands.engine.bukkit.event.list.update.UpdateEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;

public class SyncUpdateEvent extends UpdateEvent {
    public SyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
