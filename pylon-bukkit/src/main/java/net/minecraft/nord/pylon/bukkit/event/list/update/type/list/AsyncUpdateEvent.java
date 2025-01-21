package net.minecraft.nord.pylon.bukkit.event.list.update.type.list;

import net.minecraft.nord.pylon.bukkit.event.list.update.UpdateEvent;
import net.minecraft.nord.pylon.bukkit.event.list.update.type.UpdateType;

public class AsyncUpdateEvent extends UpdateEvent {
    public AsyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
