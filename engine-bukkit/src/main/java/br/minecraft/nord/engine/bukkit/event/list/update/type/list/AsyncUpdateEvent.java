package br.minecraft.nord.engine.bukkit.event.list.update.type.list;

import br.minecraft.nord.engine.bukkit.event.list.update.UpdateEvent;
import br.minecraft.nord.engine.bukkit.event.list.update.type.UpdateType;

public class AsyncUpdateEvent extends UpdateEvent {
    public AsyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
