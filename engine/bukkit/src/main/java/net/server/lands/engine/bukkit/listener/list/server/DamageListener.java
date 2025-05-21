package net.server.lands.engine.bukkit.listener.list.server;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DamageListener implements Listener {

    private final ImmutableSet<Material> ACCEPTABLE_MATERIALS = Sets.immutableEnumSet(
            Material.WOOD_SWORD, Material.STONE_SWORD, Material.IRON_SWORD, Material.GOLD_SWORD, Material.DIAMOND_SWORD,
            Material.WOOD_AXE, Material.STONE_AXE, Material.IRON_AXE, Material.DIAMOND_AXE, Material.WOOD_PICKAXE,
            Material.STONE_PICKAXE, Material.IRON_PICKAXE, Material.GOLD_PICKAXE, Material.DIAMOND_PICKAXE,
            Material.WOOD_SPADE, Material.STONE_SPADE, Material.IRON_SPADE, Material.GOLD_SPADE, Material.DIAMOND_SPADE);

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player target) {
            Player damager = getDamager(event);
            if (damager == null) return;

            ItemStack hand = damager.getItemInHand();
            double baseDamage = hand != null && ACCEPTABLE_MATERIALS.contains(hand.getType())
                    ? Math.max(4.5, event.getDamage() - 1)
                    : hand != null && hand.getType() == Material.MUSHROOM_SOUP ? 2
                    : event.getDamage();

            // Bônus de força
            PotionEffect strengthEffect = damager.getActivePotionEffects().stream()
                    .filter(potion -> potion.getType() == PotionEffectType.INCREASE_DAMAGE)
                    .findFirst()
                    .orElse(null);

            if (strengthEffect != null) {
                int strengthLevel = strengthEffect.getAmplifier() + 1;
                baseDamage += strengthLevel * 1.5;
            }

            baseDamage = Math.min(baseDamage, 10.0);

            double finalDamage = event.getFinalDamage();
            double currentHealth = Math.max(0, target.getHealth() - finalDamage);

            // Criação do evento personalizado
            PlayerDamageTargetEvent damageTargetEvent = new PlayerDamageTargetEvent(
                    damager, target,
                    (event.getDamager() instanceof Player) ? PlayerDamageTargetEvent.DamageCause.ENTITY : PlayerDamageTargetEvent.DamageCause.PROJECTILE,
                    finalDamage,
                    baseDamage,
                    currentHealth,
                    event.isCancelled()
            );

            double damage = damageTargetEvent.died() ? 0 : damageTargetEvent.getDamage();

            damageTargetEvent.setDamage(damage);

            damageTargetEvent.call();

            // Verificando a morte para garantir que o dano não acabe matando
            if (damageTargetEvent.died()) {
                event.setCancelled(true);
                event.setDamage(0); // Evita a morte padrão
            } else {
                event.setCancelled(damageTargetEvent.isCancelled());
                event.setDamage(damageTargetEvent.getDamage());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && !event.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)) {

            double damage = event.getDamage(),
                    currentHealth = player.getHealth() - damage;

            PlayerDamageEvent playerDamage = new PlayerDamageEvent(
                    player,
                    event.getCause(),
                    damage,
                    currentHealth,
                    event.getFinalDamage(),
                    event.isCancelled());

            playerDamage.call();

            damage = playerDamage.getDamage();

            if (event.getCause().equals(EntityDamageEvent.DamageCause.LAVA))
                damage = ServerOptions.LAVA_DAMAGE;

            event.setCancelled(playerDamage.isCancelled());
            event.setDamage(damage);
        }
    }

    private Player getDamager(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            return (Player) event.getDamager();
        } else if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player) {
                return (Player) projectile.getShooter();
            }
        }
        return null;
    }
}