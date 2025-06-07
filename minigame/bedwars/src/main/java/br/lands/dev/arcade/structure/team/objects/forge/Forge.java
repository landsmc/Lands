package br.lands.dev.arcade.structure.team.objects.forge;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.level.GeneratorLevel;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.generator.objects.type.forge.list.EmeraldForge;
import br.lands.dev.arcade.structure.generator.objects.type.forge.list.GoldForge;
import br.lands.dev.arcade.structure.generator.objects.type.forge.list.IronForge;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
@RequiredArgsConstructor
public class Forge {

    private final Arena arena;
    private final Team team;

    private volatile GeneratorLevel level = GeneratorLevel.NONE;

    private final Map<String, ForgeGenerator> generators = new ConcurrentHashMap<>();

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

    public synchronized void upgrade() {
        GeneratorLevel currentLevel = getLevel();

        if (isHighest()) return;

        GeneratorLevel next = GeneratorLevel.values()[currentLevel.ordinal() + 1];

        try {
            // Adicionar gerador de esmeraldas
            if (next.equals(GeneratorLevel.THREE)) {
                EmeraldForge emerald = new EmeraldForge(arena, team);
                generators.put(emerald.getIdentifier(), emerald);
            }

            // Atualizar geradores existentes
            for (ForgeGenerator generator : generators.values()) {
                if (!next.equals(GeneratorLevel.THREE)) {
                    int percentage = next.equals(GeneratorLevel.ONE) ? 50 :
                            next.equals(GeneratorLevel.TWO) ? 100 : 200;
                    double productionFactor = 1 + (percentage / 100.0);

                    long originalTime = generator.getOriginTime();
                    long newTime = (long) (originalTime / productionFactor);

                    generator.setOriginTime(newTime);

                    // CORREÇÃO: Resetar o tempo corretamente
                    generator.resetTime();
                }

                generator.setLevel(next);
            }

            this.level = next;
        } catch (Exception e) {
            // Log do erro para debug
            e.printStackTrace();
        }
    }

    // Método para verificar e corrigir forjas "presas"
    public void checkAndFixGenerators() {
        long currentTime = System.currentTimeMillis();

        for (ForgeGenerator generator : generators.values()) {
            // Se o gerador está "preso" há mais de 30 segundos
            if (!generator.isDone() && (currentTime - generator.getUpdateAt()) > 30000) {
                generator.forceReset();
            }
        }
    }

    // Método para limpar recursos
    public void cleanup() {
        for (ForgeGenerator generator : generators.values()) {
            if (generator instanceof IronForge) {
                ((IronForge) generator).cleanup();
            }
        }
        generators.clear();
    }
}