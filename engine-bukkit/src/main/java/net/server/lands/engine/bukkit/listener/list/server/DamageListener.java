package net.server.lands.engine.bukkit.listener.list.server;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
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

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player damager = getDamager(event), target = (Player) event.getEntity();
            if (damager == null || target == null) return;

            ItemStack hand = damager.getItemInHand();

            double finalDamage = event.getDamage();

            // Verifica se o jogador tem o efeito de Força
            PotionEffect strengthEffect = damager.getActivePotionEffects().stream()
                    .filter(potion -> potion.getType() == PotionEffectType.INCREASE_DAMAGE)
                    .findFirst()
                    .orElse(null);

            if (strengthEffect != null) {
                int strengthLevel = strengthEffect.getAmplifier() + 1; // Nível começa do 0, então somamos 1
                double strengthBonus = strengthLevel * 1.5; // Reduzimos o bônus padrão de 3 para 1.5 por nível
                finalDamage += strengthBonus;
            }

            // Ajuste para armas aceitas
            if (hand != null && ACCEPTABLE_MATERIALS.contains(hand.getType())) {
                finalDamage = Math.max(4.5, finalDamage - 1);
            } else if (hand != null && hand.getType() == Material.MUSHROOM_SOUP) {
                finalDamage = 2;
            }

            // Definir um limite máximo de dano (ajustável)
            finalDamage = Math.min(finalDamage, 10.0); // Máximo de 5 corações de dano por hit

            // Ajuste para evitar morte instantânea
            double currentHealth = target.getHealth() - finalDamage;
            currentHealth = Math.max(0.5, currentHealth); // Evita que o jogador morra em 1 hit inesperado

            PlayerDamageTargetEvent damageTargetEvent = new PlayerDamageTargetEvent(
                    damager, target,
                    (event.getDamager() instanceof Player) ? PlayerDamageTargetEvent.DamageCause.ENTITY : PlayerDamageTargetEvent.DamageCause.PROJECTILE,
                    event.getFinalDamage(),
                    finalDamage,
                    currentHealth,
                    event.isCancelled()
            );

            damageTargetEvent.call();

            event.setCancelled(damageTargetEvent.isCancelled());
            event.setDamage(damageTargetEvent.getDamage());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && !event.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)) {
            Player player = (Player) event.getEntity();

            double damage = event.getDamage();
            double currentHealth = player.getHealth() - damage;

            // Proteção para evitar morte instantânea
            currentHealth = Math.max(0.5, currentHealth);

            PlayerDamageEvent playerDamage = new PlayerDamageEvent(
                    player,
                    event.getCause(),
                    damage,
                    currentHealth,
                    event.getFinalDamage(),
                    event.isCancelled());

            playerDamage.call();

            event.setCancelled(playerDamage.isCancelled());
            event.setDamage(playerDamage.getDamage());
        }
    }

    private Player getDamager(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            return (Player) event.getDamager();
        } else if (event.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile) event.getDamager();
            if (projectile.getShooter() instanceof Player) {
                return (Player) projectile.getShooter();
            }
        }
        return null;
    }
}
