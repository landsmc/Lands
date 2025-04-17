package net.server.lands.arcade.game.objects.team.data.structure.forge;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.generator.stage.Stage;
import net.server.lands.arcade.game.objects.generator.type.forge.ForgeGenerator;
import net.server.lands.arcade.game.objects.generator.type.forge.list.*;
import net.server.lands.arcade.game.objects.team.Team;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class Forge {

    private final Team team;

    private Stage stage = Stage.NONE;

    private final List<ForgeGenerator> generators = new ArrayList<>();

    public boolean canPurchase(Player player) {
        if (isHighest()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextCost();
    }

    public Arena getArena() {
        return team.getArena();
    }

    public int getNextCost() {
        Stage next = Stage.values()[stage.ordinal() + 1];

        return getArena().getSlot().ordinal() >= Slot.TRIO.ordinal() ? next.getCost() * 2 : next.getCost();
    }

    public boolean isLevel(Stage level) {
        return this.stage.ordinal() >= level.ordinal();
    }

    public boolean isHighest() {
        return isLevel(Stage.FOUR);
    }

    public void spawn() {
        generators.addAll(List.of(new IronForge(team), new GoldForge(team)));
    }

    public void upgrade() {
        Stage level = getStage();

        if (isHighest()) return;

        Stage next = Stage.values()[level.ordinal() + 1];

        // Adicionar gerador de esmeraldas
        if (next.equals(Stage.THREE))
            generators.add(new EmeraldForge(team));

        for (ForgeGenerator generator : generators) {
            if (!next.equals(Stage.THREE)) {
                int percentage = next.equals(Stage.ONE) ? 50 : next.equals(Stage.TWO) ? 100 : 200;
                double productionFactor = 1 + (percentage / 100.0); // fator de aumento de produção

                long time = generator.getTimeToSpawn();
                long newTime = (long) (time / productionFactor); // diminuir o tempo de geração

                generator.setTimeToSpawn(newTime);
                generator.setUpdateAt(newTime);
            }

            generator.setStage(next);
        }

        this.stage = next;
    }
}