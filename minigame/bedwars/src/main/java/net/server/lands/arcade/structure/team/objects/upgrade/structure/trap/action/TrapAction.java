package net.server.lands.arcade.structure.team.objects.upgrade.structure.trap.action;

import net.server.lands.arcade.structure.team.Team;
import org.bukkit.entity.Player;

public interface TrapAction {
    void execute(Player executor, Team team);
}
