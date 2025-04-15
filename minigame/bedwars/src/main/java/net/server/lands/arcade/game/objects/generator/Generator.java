package net.server.lands.arcade.game.objects.generator;

import de.tr7zw.changeme.nbtapi.NBT;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.generator.stage.Stage;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import net.server.lands.engine.util.list.StringUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

@Getter
@Setter
@RequiredArgsConstructor
public abstract class Generator {

    private final Mineral mineral;
    private final Location center;

    private Stage stage = Stage.ONE;

    private int drops = 0, maxDrops = -1;

    public abstract boolean canDrop();

    public ItemStack getItem() {
        return new ItemStack(mineral.getMaterial());
    }

    public void drop(Arena arena, Location... centers) {
        if (maxDrops <= 0 || drops >= maxDrops) return;

        for (Location center : centers) {
            World world = center.getWorld();

            if (world == null) return;

            // Centraliza a localização exatamente no meio do bloco
            center = arena.getMap().isNormal()
                    ? center.clone().add(0.5, 0, 0.5)
                    : Cuboid.getBlockCenter(center);

            center = center.clone().add(0, 1.0, 0);

            ItemStack stack = getItem();

            ItemMeta meta = stack.getItemMeta();

            meta.setDisplayName(mineral.name().toLowerCase() + "-" + StringUtil.generateExclusiveCode(6));
            stack.setItemMeta(meta);

            Item item = world.dropItem(center, stack);

            item.teleport(center);
            item.setVelocity(new Vector(0, 0, 0));

            NBT.modify(item, nbt -> {
                nbt.setString("mineral", mineral.name().toLowerCase());
                nbt.setString("arena", arena.id());
            });

            drops++;
        }
    }
}
