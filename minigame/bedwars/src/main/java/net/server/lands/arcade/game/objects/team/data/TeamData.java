package net.server.lands.arcade.game.objects.team.data;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.objects.team.data.structure.enums.Armor;
import net.server.lands.arcade.game.objects.team.data.structure.enums.Haste;
import net.server.lands.arcade.game.objects.team.data.structure.enums.Sword;
import net.server.lands.arcade.game.objects.team.data.structure.forge.Forge;
import net.server.lands.arcade.game.objects.team.data.structure.trap.Trap;
import net.server.lands.engine.api.arcade.objects.room.team.objects.IslandArea;

import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class TeamData {

    private final Map<UUID, Long> invaders = new ConcurrentHashMap<>();

    private IslandArea area;
    private Forge forge;

    private Haste haste;
    private Sword sword;
    private Armor armor;

    private boolean autoRegeneration = false;

    private final Queue<Trap> traps = new LinkedList<>();
}
