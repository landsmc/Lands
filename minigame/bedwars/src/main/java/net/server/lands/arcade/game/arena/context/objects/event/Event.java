package net.server.lands.arcade.game.arena.context.objects.event;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.arena.context.objects.event.phase.EventPhase;

@Getter
@Setter
public class Event {

    private EventPhase phase = EventPhase.DIAMOND_GENERATOR_II;

    private int time = 60 * 5;

    public void handle(Arena arena) {
        this.phase.getAction().execute(arena);

        if (isNotPhase(EventPhase.SUDDEN_DEATH)) {
            this.phase = EventPhase.values()[phase.ordinal() + 1];
            this.time = 60 * 5;
        }
    }

    public boolean isNotPhase(EventPhase phase) {
        return !this.phase.equals(phase);
    }
}
