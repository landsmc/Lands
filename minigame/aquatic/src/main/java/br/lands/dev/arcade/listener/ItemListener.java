package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.Aquatic;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.cooldown.Cooldown;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.bukkit.service.manager.list.CooldownManager;
import br.lands.dev.engine.util.list.StringUtil;
import br.lands.dev.engine.util.list.TimeUtil;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static br.lands.dev.engine.util.list.bukkit.BukkitUtil.consumeItem;

public class ItemListener implements Listener {
    private final List<EntityDamageEvent.DamageCause> causes = Arrays.asList(EntityDamageEvent.DamageCause.BLOCK_EXPLOSION,
            EntityDamageEvent.DamageCause.ENTITY_EXPLOSION);

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        User user = (User) User.of(player.getUniqueId());
        if (user == null || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (event.getItem() == null || event.getItem().getType() == null) return;

        switch (event.getItem().getType()) {
            case MAGMA_CREAM: {
                /* Cooldowns Keys */
                String SLINGSHOT_COOLDOWN = "Estilingue";

                if (hasCooldown(player, SLINGSHOT_COOLDOWN)) return;

                consumeItem(player);

                Vector vector = player.getEyeLocation().getDirection().multiply(1.1F).setY(1.2F);

                player.setFallDistance(-1.0F);
                player.setVelocity(vector);

                playSlimeSounds(player);

                setCooldown(player, SLINGSHOT_COOLDOWN, 3);
                break;
            }

            case FIREBALL: {
                if (hasCooldown(player, "Fireball")) return;

                consumeItem(player);

                Fireball fireball = player.launchProjectile(Fireball.class);

                fireball.getWorld().playSound(fireball.getLocation(), Sound.GHAST_FIREBALL, 1, 1);

                fireball.setYield(0);
                fireball.setFireTicks(0);
                fireball.setIsIncendiary(false);

                setCooldown(player, "Fireball", 1);
                break;
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        User user = (User) User.of(player.getUniqueId());
        if (user == null || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlockPlaced();
        if (block == null || block.getType().equals(Material.AIR)) return;

        Arena arena = user.getArena();
        Location location = block.getLocation().clone();
        if (block.getType().equals(Material.TNT)) {
            Location adjustedLocation = location.clone().add(0.5, 0.5, 0.5);

            // Criar holograma de contagem
            arena.getAliveUsers().forEach(target -> {
                Player bukkitPlayer = target.getAccount().player();

                // Renderizar holograma
                if (bukkitPlayer != null) {
                    HologramClient hologram = BukkitEngine.getManager().getHologram().spawnClient(
                            bukkitPlayer, "tnt-" + StringUtil.generateNumberCode(5),
                            adjustedLocation.clone().subtract(0, 1.5, 0)
                    );

                    final long endTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(3);

                    hologram.setText(Collections.singletonList("§c" + TimeUtil.formatCooldown(endTime) + "..."));

                    hologram.spawnTo(bukkitPlayer);

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            long remainingTime = endTime - System.currentTimeMillis();

                            if (remainingTime <= 0) {
                                cancel();
                                BukkitEngine.getManager().getHologram().removeClient(hologram);
                                return;
                            }

                            hologram.setText(0, "§c" + TimeUtil.formatCooldown(endTime) + "...");
                        }
                    }.runTaskTimer(Aquatic.getInstance(), 0, 1);
                }
            });

            TNTPrimed tntPrimed = location.getWorld().spawn(adjustedLocation, TNTPrimed.class);

            block.setType(Material.AIR);

            tntPrimed.setIsIncendiary(false);
            tntPrimed.setYield(0);
            tntPrimed.setFuseTicks(60);
            tntPrimed.setFireTicks(0);

            tntPrimed.setVelocity(new Vector(0, 0, 0));
            tntPrimed.teleport(adjustedLocation);

            location.getWorld().playSound(adjustedLocation, Sound.FUSE, 1F, 0.8F);
        }
    }

//    @EventHandler
//    public void onProjectileHit(ProjectileHitEvent event) {
//        Projectile projectile = event.getEntity();
//
//        if (projectile instanceof Fireball) {
//            if (event.getHitEntity() instanceof Fireball) return;
//
//            World world = projectile.getWorld();
//            Location location = projectile.getLocation();
//            int yield = 3;
//            world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);
////            List<Block> blocks = new ArrayList<>(Cuboid.getBlocksFromCenter(projectile, yield));
////            blocks.removeIf(block -> block.getType().isOre());
//            EntityExplodeEvent entityExplodeEvent = new EntityExplodeEvent(projectile, location, new ArrayList<>(), yield);
//            Bukkit.getPluginManager().callEvent(entityExplodeEvent);
//        }
//    }

@EventHandler
public void onProjectileHit(ProjectileHitEvent event) {
    Projectile projectile = event.getEntity();

    if (!(projectile instanceof Fireball)) return;

    World world = projectile.getWorld();
    Location location = projectile.getLocation();
    int yield = 3;

    world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);

    EntityExplodeEvent entityExplodeEvent =
            new EntityExplodeEvent(projectile, location, new ArrayList<>(), yield);
    Bukkit.getPluginManager().callEvent(entityExplodeEvent);
}

    @EventHandler
    public void onProjectileDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Fireball)) return;

        Fireball fireball = (Fireball) event.getDamager();
        Entity hitEntity = event.getEntity();

        World world = fireball.getWorld();
        Location location = hitEntity.getLocation();
        int yield = 3;

        world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);

        EntityExplodeEvent entityExplodeEvent =
                new EntityExplodeEvent(fireball, location, new ArrayList<>(), yield);
        Bukkit.getPluginManager().callEvent(entityExplodeEvent);
    }

    @EventHandler
    public void onPotionConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (!Item.exists(event.getItem())) return;

        Item item = Item.convertItem(event.getItem());

        if (item.hasTag("strength_potion")) {
            event.setCancelled(true);

            player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * 15, 0));

            BukkitUtil.consumeItem(player);
            return;
        }

        if (item.hasTag("speed_potion")) {
            event.setCancelled(true);

            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 8, 0));

            BukkitUtil.consumeItem(player);
        }

        Item.getItemList().removeIf(stack -> stack.isSimilar(item));
    }

    @EventHandler
    public void entityDamageEvent(EntityDamageEvent event) {
        Entity entity = event.getEntity();

        if (entity instanceof Player && causes.contains(event.getCause()))
            event.setCancelled(true);
    }

    @EventHandler
    public void onEntityExplodes(EntityExplodeEvent event) {
        Entity entity = event.getEntity();

        Location location = event.getLocation();

        World world = location.getWorld();

        Arena arena = (Arena) BukkitEngine.getManager().getArcade().getArenas().stream()
                .filter(room -> room.getWorld().equals(world)).findFirst().orElse(null);

        if (entity instanceof TNTPrimed && event.blockList().isEmpty()) {
            int yield = 2;

            world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);

            List<Block> blocks = new ArrayList<>(Cuboid.getBlocksFromCenter(entity, yield));

            blocks.removeIf(block -> block.getType().name().contains("_ORE"));

            EntityExplodeEvent entityExplodeEvent = new EntityExplodeEvent(entity, location, blocks, yield);

            Bukkit.getPluginManager().callEvent(entityExplodeEvent);
        }

        event.setCancelled(true);

        if (arena != null) {
            for (Player player : arena.getPlayers()) {
                if (player.getLocation().distance(location) <= 5) {
                    Vector direction = player.getLocation().toVector().subtract(location.toVector());

                    if (direction.length() > 0)
                        direction.normalize();
                    else
                        direction = new Vector(0, 0, 1);

                    double horizontal = entity instanceof TNTPrimed ? 2.5 : entity instanceof Fireball ? 3.2 : 0;

                    Vector horizontalVelocity = direction.multiply(horizontal);

                    double vertical = entity instanceof TNTPrimed ? 1.1 : entity instanceof Fireball ? 1.080 : 0;

                    horizontalVelocity.setY(vertical);

                    player.setVelocity(horizontalVelocity);
                }
            }

//            Engine.getExecutor().sync(() -> {
//                List<Block> blocks = event.blockList()
//                        .stream()
//                        .filter(block -> BLOCKS_PERMITTED_TO_EXPLODE.contains(block.getType()) && arena.isReversible(block))
//                        .limit(Engine.getRandom().ints(5, 8).findFirst().orElse(5))
//                        .toList();
//
//                for (Block block : blocks) {
//                    if (block.isEmpty()) continue;
//
//                    block.breakNaturally();
//                }
//            }, 2L);
        }
    }

    protected boolean hasCooldown(Player player, String name) {
        CooldownManager manager = BukkitEngine.getManager().getCooldown();

        if (manager.hasCooldown(player, "item-" + name)) {
            Cooldown cooldown = manager.getCooldown(player, "item-" + name);

            if (cooldown == null) return false;

            player.sendMessage("§cAguarde " + new DecimalFormat("#.#").format(cooldown.getRemaining()) + " para usar " + name + " novamente.");
            return true;
        }

        return false;
    }

    protected void setCooldown(Player player, String name, long time) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Cooldown cooldown = new Cooldown("item-" + name, time);

        cooldown.setShowBar(true);

        BukkitEngine.getManager().getCooldown().addCooldown(player, cooldown);
    }

    public void playSlimeSounds(Player player) {
        float[] pitches = {1.0f, 2.0f, 3.0f, 4.0f};

        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                if (index >= pitches.length) {
                    cancel();
                    return;
                }

                float pitch = pitches[index];
                player.playSound(player.getLocation(), Sound.SLIME_WALK, 1.5f, pitch);
                index++;
            }
        }.runTaskTimer(Aquatic.getInstance(), 0L, 3L);
    }
}
