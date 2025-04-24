package net.server.lands.arcade.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.engine.bukkit.service.event.EventHandler;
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
