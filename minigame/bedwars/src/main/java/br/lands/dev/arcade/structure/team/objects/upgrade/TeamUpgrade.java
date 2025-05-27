package br.lands.dev.arcade.structure.team.objects.upgrade;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.armor.ArmorProtection;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.haste.Haste;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.sword.Sword;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.trap.Trap;

import java.util.LinkedList;
import java.util.Queue;

@Getter
@Setter
public class TeamUpgrade {

    private Haste haste;
    private Sword sword;

    private ArmorProtection armor;

    private boolean autoRegeneration = false;

    private final Queue<Trap> traps = new LinkedList<>();
}
