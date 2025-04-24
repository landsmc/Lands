package net.server.lands.arcade.game.arena.context;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.context.objects.event.Event;
import net.server.lands.arcade.game.arena.context.objects.top.Top;
import net.server.lands.arcade.game.arena.context.objects.top.enums.TopType;
import net.server.lands.arcade.game.arena.context.objects.top.type.BedDestructionTop;
import net.server.lands.arcade.game.arena.context.objects.top.type.FinalKillTop;
import net.server.lands.arcade.structure.generator.objects.type.ore.OreGenerator;

import java.util.*;

@Getter
@Setter
public class ArenaContext {

    private Event event;

    private final List<Top> tops = new ArrayList<>(Arrays.asList(new FinalKillTop(), new BedDestructionTop()));

    private final List<OreGenerator> generators = new ArrayList<>();

    private boolean counterEnabled = true;

    public Top getTop(TopType type) {
        return tops.stream().filter(top -> top.getType().equals(type)).findFirst().orElse(null);
    }
}
