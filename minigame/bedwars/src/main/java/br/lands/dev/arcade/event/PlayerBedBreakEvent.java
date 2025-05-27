package br.lands.dev.arcade.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.engine.bukkit.event.EventHandler;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public class PlayerBedBreakEvent extends EventHandler {

    private final Player player;

    private final Arena arena;
    private final Team team, bedTeam;

    private final Location location;
}
