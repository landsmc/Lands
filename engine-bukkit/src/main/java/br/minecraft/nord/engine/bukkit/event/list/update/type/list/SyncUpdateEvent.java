package br.minecraft.nord.engine.bukkit.event.list.update.type.list;

import br.minecraft.nord.engine.bukkit.event.list.update.UpdateEvent;
import br.minecraft.nord.engine.bukkit.event.list.update.type.UpdateType;

public class SyncUpdateEvent extends UpdateEvent {
    public SyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
