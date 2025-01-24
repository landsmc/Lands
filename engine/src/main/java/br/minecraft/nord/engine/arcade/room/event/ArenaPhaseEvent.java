package br.minecraft.nord.engine.arcade.room.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.engine.arcade.room.Room;
import br.minecraft.nord.engine.arcade.room.phase.RoomPhase;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@AllArgsConstructor
public class ArenaPhaseEvent extends Event {

    private final Room arena;
    private final RoomPhase phase;

    public boolean isPhase(RoomPhase phase) {
        return this.phase.equals(phase);
    }

    @Getter
    private static final HandlerList handlerList = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }
}
