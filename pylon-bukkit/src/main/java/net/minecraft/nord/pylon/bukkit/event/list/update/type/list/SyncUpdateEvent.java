package net.minecraft.nord.pylon.bukkit.event.list.update.type.list;

import net.minecraft.nord.pylon.bukkit.event.list.update.UpdateEvent;
import net.minecraft.nord.pylon.bukkit.event.list.update.type.UpdateType;

public class SyncUpdateEvent extends UpdateEvent {
    public SyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
