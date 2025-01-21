package net.minecraft.nord.pylon.bukkit.event.list.update;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.nord.pylon.bukkit.event.EventHandler;
import net.minecraft.nord.pylon.bukkit.event.list.update.type.UpdateType;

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
