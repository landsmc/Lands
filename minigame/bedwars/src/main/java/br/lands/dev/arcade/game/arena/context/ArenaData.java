package br.lands.dev.arcade.game.arena.context;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.arcade.game.arena.context.objects.event.Event;
import br.lands.dev.arcade.game.arena.context.objects.top.Top;
import br.lands.dev.arcade.game.arena.context.objects.top.enums.TopType;
import br.lands.dev.arcade.game.arena.context.objects.top.type.BedDestructionTop;
import br.lands.dev.arcade.game.arena.context.objects.top.type.FinalKillTop;
import br.lands.dev.arcade.structure.generator.objects.type.ore.OreGenerator;

import java.util.*;

@Getter
@Setter
public class ArenaData {

    private Event event;

    private final List<Top> tops = new ArrayList<>(Arrays.asList(new FinalKillTop(), new BedDestructionTop()));

    private final List<OreGenerator> generators = new ArrayList<>();

    private boolean counterEnabled = true;

    public Top getTop(TopType type) {
        return tops.stream().filter(top -> top.getType().equals(type)).findFirst().orElse(null);
    }
}
