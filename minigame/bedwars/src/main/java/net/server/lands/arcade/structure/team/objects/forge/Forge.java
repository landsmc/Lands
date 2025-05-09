package net.server.lands.arcade.structure.team.objects.forge;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.generator.objects.level.GeneratorLevel;
import net.server.lands.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import net.server.lands.arcade.structure.generator.objects.type.forge.list.EmeraldForge;
import net.server.lands.arcade.structure.generator.objects.type.forge.list.GoldForge;
import net.server.lands.arcade.structure.generator.objects.type.forge.list.IronForge;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

@Getter
@Setter
@RequiredArgsConstructor
public class Forge {

    private final Arena arena;
    private final Team team;

    private GeneratorLevel level = GeneratorLevel.NONE;

    private final Map<String, ForgeGenerator> generators = Collections.synchronizedMap(new HashMap<>());

    public boolean canPurchase(Player player) {
        if (isHighest()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextCost();
    }

    public int getNextCost() {
        GeneratorLevel next = GeneratorLevel.values()[level.ordinal() + 1];

        return arena.getSlot().ordinal() >= Slot.TRIO.ordinal() ? next.getCost() * 2 : next.getCost();
    }

    public boolean isLevel(GeneratorLevel level) {
        return this.level.ordinal() >= level.ordinal();
    }

    public boolean isHighest() {
        return isLevel(GeneratorLevel.FOUR);
    }

    public void spawn() {
        IronForge iron = new IronForge(arena, team);
        GoldForge gold = new GoldForge(arena, team);

        generators.put(iron.getIdentifier(), iron);
        generators.put(gold.getIdentifier(), gold);
    }

    public void upgrade() {
        GeneratorLevel level = getLevel();

        if (isHighest()) return;

        GeneratorLevel next = GeneratorLevel.values()[level.ordinal() + 1];

        // Adicionar gerador de esmeraldas
        if (next.equals(GeneratorLevel.THREE)) {
            EmeraldForge emerald = new EmeraldForge(arena, team);

            generators.put(emerald.getIdentifier(), emerald);
        }

        for (ForgeGenerator generator : generators.values()) {
            if (!next.equals(GeneratorLevel.THREE)) {
                int percentage = next.equals(GeneratorLevel.ONE) ? 50 : next.equals(GeneratorLevel.TWO) ? 100 : 200;
                double productionFactor = 1 + (percentage / 100.0); // fator de aumento de produção

                long time = generator.getOriginTime();
                long newTime = (long) (time / productionFactor); // diminuir o tempo de geração

                generator.setOriginTime(newTime);
                generator.setUpdateAt(newTime);
            }

            generator.setLevel(next);
        }

        this.level = next;
    }
}
