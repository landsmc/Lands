package net.server.lands.engine.bukkit.service.event.list.update.type.list;

import net.server.lands.engine.bukkit.service.event.list.update.UpdateEvent;
import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;

public class AsyncUpdateEvent extends UpdateEvent {
    public AsyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
