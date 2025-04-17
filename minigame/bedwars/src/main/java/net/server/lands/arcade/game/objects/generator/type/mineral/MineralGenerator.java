package net.server.lands.arcade.game.objects.generator.type.mineral;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.generator.Generator;
import net.server.lands.arcade.game.objects.generator.stage.Stage;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

@Getter
@Setter
public abstract class MineralGenerator extends Generator {

    private final int id;

    private final Arena arena;

    private HologramServer hologram;

    private int updateTime, time;

    public MineralGenerator(int id, Arena arena, Mineral mineral, int updateTime) {
        super(mineral, arena.getLocation("ore_generator_" + mineral.name().toLowerCase() + "_" + id)); // ore_generator_diamond_1

        this.id = id;
        this.arena = arena;

        this.updateTime = updateTime;
        this.time = updateTime;

        setStage(Stage.ONE);

        buildHeadRotation();
    }

    public abstract void spawn();

    @Override
    public boolean canDrop() {
        return time <= 0;
    }

    public String getIdentifier() {
        return "ore_generator_" + getMineral().name().toLowerCase() + "_" + id;
    }

    public void buildHeadRotation() {
        Location location = getCenter();

        /* Caso a localização existir, criar a cabeça */
        if (location != null) {
            location = location.clone().add(0, 2.2, 0);

            ItemStack helmet = new ItemStack(Material.getMaterial(getMineral().getMaterial().name() + "_BLOCK"));

            location = arena.getMap().isNormal() ? location.clone().add(0.5, 0, 0.5) : Cuboid.getBlockCenter(location);

            this.hologram = BukkitEngine.getManager().getHologram().spawnServer(getIdentifier(), location);

            hologram.setText(Arrays.asList(
                    "§eNível §c" + getStage().getId(),
                    getMineral().getColor() + "§l" + getMineral().getName(),
                    "§eGera em §c" + getTime() + "§e segundos"
            ));

            hologram.addAnimatedRow(helmet);

        }
    }
}