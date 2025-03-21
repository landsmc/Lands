package net.server.lands.arcade.game.list.fireball.assets;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.List;
import java.util.Set;

public class FireballAssets {

    public static final List<Material> DESTRUCTIBLE_BLOCKS = ImmutableList.of(
            Material.ENDER_STONE, Material.WOOD, Material.BED_BLOCK
    );

    public static final List<EntityDamageEvent.DamageCause> CAUSES = ImmutableList.of(
            EntityDamageEvent.DamageCause.PROJECTILE, EntityDamageEvent.DamageCause.BLOCK_EXPLOSION, EntityDamageEvent.DamageCause.ENTITY_EXPLOSION);

    public static final Set<Material> BLOCKS_PERMITTED_TO_EXPLODE = ImmutableSet.of(
            Material.ENDER_STONE, Material.WOOD, Material.WOOL, Material.STAINED_CLAY
    );

}
