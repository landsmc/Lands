package br.lands.dev.arcade.structure.generator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.level.GeneratorLevel;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import br.lands.dev.engine.util.list.StringUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

@Getter
@Setter
@RequiredArgsConstructor
public abstract class Generator {

    private final String code = StringUtil.generateExclusiveCode(8);

    private final BedOre ore;
    private final Location location;

    private GeneratorLevel level = GeneratorLevel.NONE;

    private int drops = 0, maxDrops = -1;

    public abstract boolean hasPendentUpdate();

    public boolean isFull() {
        return drops >= getMaxDrops();
    }

    public ItemStack getDrop() {
        return new ItemStack(getOre().getMaterial());
    }

    public void drop(Arena arena, Location... centers) {
        for (Location center : centers) {
            World world = center.getWorld();

            if (world == null) return;

            center = arena.getMap().isNormal()
                    ? center.clone().add(0.5, 0, 0.5)
                    : Cuboid.getBlockCenter(center);

            center = center.clone().add(0, 1.0, 0);
            int q = 0;
            for (Entity entity : center.getWorld().getNearbyEntities(center, 0.5, 0.5, 0.5)) {
                if (entity instanceof Item)
                    q++;
            }

            if (q >= getMaxDrops()) continue;

            ItemStack stack = getDrop();

            ItemMeta meta = stack.getItemMeta();

            String oreName = getOre().name().toLowerCase();

            String uniqueId = StringUtil.generateExclusiveCode(6);

            String fullDisplayName = oreName + "-" + uniqueId + "-"
                                     + (this instanceof ForgeGenerator ? ((ForgeGenerator) this).getIdentifier() : code);

            meta.setDisplayName(fullDisplayName);
            stack.setItemMeta(meta);

            Item item = world.dropItem(center, stack);

            item.teleport(center);
            item.setVelocity(new Vector(0, 0, 0));

            drops++;
        }
    }
}
