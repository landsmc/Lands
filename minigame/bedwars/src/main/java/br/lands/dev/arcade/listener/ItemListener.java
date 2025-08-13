package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.BedWars;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.egg.EggBridgeManager;
import br.lands.dev.arcade.structure.egg.EggBridgeTask;
import br.lands.dev.arcade.structure.hook.FishermanHook;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.cooldown.Cooldown;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;
import br.lands.dev.engine.bukkit.event.list.update.type.list.SyncUpdateEvent;
import br.lands.dev.engine.bukkit.service.manager.list.CooldownManager;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.util.list.StringUtil;
import br.lands.dev.engine.util.list.TimeUtil;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import net.minecraft.server.v1_8_R3.EntityFishingHook;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import xyz.xenondevs.particle.ParticleBuilder;
import xyz.xenondevs.particle.ParticleEffect;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static br.lands.dev.engine.util.list.bukkit.BukkitUtil.consumeItem;
import static br.lands.dev.engine.util.list.bukkit.BukkitUtil.removeItemInHand;

public class ItemListener implements Listener {

    private final BedWars plugin;

    private final String SPAWNED_BY_KEY = "spawnedBy";

    private final List<EntityDamageEvent.DamageCause> causes;

    private final Map<UUID, FishermanHook> activeHooks = new HashMap<>();

    private final Set<Material> BLOCKS_PERMITTED_TO_EXPLODE = Stream
            .of(Material.ENDER_STONE, Material.WOOD, Material.WOOL, Material.STAINED_CLAY)
            .collect(Collectors.toSet());

    public ItemListener() {
        this.plugin = BedWars.getPlugin(BedWars.class);

        this.causes = Arrays.asList(
                EntityDamageEvent.DamageCause.BLOCK_EXPLOSION,
                EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
        );
    }

    @EventHandler
    public void onUtilityItems(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) return;

        Arena arena = user.getArena();

        Team team = user.getTeam();

        ItemStack hand = player.getItemInHand();

        if (arena.isState(RoomState.PLAYING) && hand != null && !hand.getType().equals(Material.AIR)) {

            BedWarsItem holding = user.getHoldingItem();

            if (holding == null) return;

            /*
             Ações com o clique direito
             */
            if (event.getAction().name().contains("RIGHT")) {

                switch (holding) {
                    case UTIL_HOOK -> {

                        String HOOK_COOLDOWN_KEY = "Gancho";

                        if (hasCooldown(player, HOOK_COOLDOWN_KEY)) {
                            event.setCancelled(true);
                            return;
                        }

                        if (activeHooks.containsKey(player.getUniqueId())) {
                            FishermanHook hook = activeHooks.get(player.getUniqueId());

                            if (hook == null || !hook.isHooked()) {
                                player.sendMessage("§cVocê não fisgou ninguém para puxar!");
                                return;
                            }

                            Entity hookedEntity = hook.hooked;

                            if (!(hookedEntity instanceof Player target)) {
                                player.sendMessage("§cA entidade fisgada não é um jogador!");
                                return;
                            }

                            Vector pull = player.getLocation().toVector()
                                    .subtract(target.getLocation().toVector())
                                    .normalize()
                                    .multiply(1.75);

                            pull.setY(0.2);

                            target.setVelocity(pull);

                            consumeItem(player);

                            player.sendMessage("§aVocê puxou o jogador!");
                            target.sendMessage("§eVocê está sendo puxado!");

                            setCooldown(player, HOOK_COOLDOWN_KEY, 2);

                            hook.remove();

                            activeHooks.remove(player.getUniqueId());
                            return;
                        }

                        FishermanHook hook = new FishermanHook(player.getWorld(), ((CraftPlayer) player).getHandle());

                        hook.spawn(player.getLocation());

                        // Define a velocidade
                        hook.motX = player.getLocation().getDirection().getX() * 1.5;
                        hook.motY = player.getLocation().getDirection().getY() * 1.5;
                        hook.motZ = player.getLocation().getDirection().getZ() * 1.5;

                        activeHooks.put(player.getUniqueId(), hook);

                        BukkitUtil.playCustomMultipleSound(player, Sound.NOTE_PLING, new float[]{3f, 2f, 1f});

                        // Tarefa que checa se o gancho sumiu sozinho
                        new BukkitRunnable() {
                            @Override
                            public void run() {

                                if (!player.isOnline() || hook.shouldRemove()) {
                                    hook.remove();

                                    activeHooks.remove(player.getUniqueId());
                                    cancel();
                                    return;
                                }


                            }
                        }.runTaskTimer(plugin, 1L, 5L);
                    }

                    case UTIL_TRACKING -> player.performCommand("bussola");

                    case UTIL_SLINGSHOT -> {
                        String SLINGSHOT_COOLDOWN = "Estilingue";

                        if (arena.isType(RoomType.RANKED)) return;

                        if (hasCooldown(player, SLINGSHOT_COOLDOWN)) return;

                        consumeItem(player);

                        Vector vector = player.getEyeLocation().getDirection().multiply(1.1F).setY(1.2F);

                        player.setFallDistance(-1.0F);
                        player.setVelocity(vector);

                        BukkitUtil.playCustomMultipleSound(player, Sound.SLIME_WALK, new float[]{1f, 2f, 3f, 4f});

                        setCooldown(player, SLINGSHOT_COOLDOWN, 3);
                    }

                    case UTIL_FIREBALL -> {
                        if (hasCooldown(player, "Fireball")) return;

                        consumeItem(player);

                        Fireball fireball = player.launchProjectile(Fireball.class);

                        fireball.getWorld().playSound(fireball.getLocation(), Sound.GHAST_FIREBALL, 1, 1);

                        fireball.setYield(0);
                        fireball.setFireTicks(0);
                        fireball.setIsIncendiary(false);
                    }

                    case UTIL_MOTH_BALL -> {
                        String MOTH_COOLDOWN_KEY = "Traças";

                        if (hasCooldown(player, MOTH_COOLDOWN_KEY)) {
                            event.setCancelled(true);
                            return;
                        }

                        Snowball snowball = player.launchProjectile(Snowball.class);

                        snowball.setVelocity(snowball.getVelocity().multiply(1.5));

                        snowball.setMetadata(SPAWNED_BY_KEY, new FixedMetadataValue(plugin, team.getPlayers()));

                        setCooldown(player, MOTH_COOLDOWN_KEY, 15);
                    }

                    case UTIL_DEFENSE -> {
                        String GOLEM_COOLDOWN_KEY = "Golem";

                        if (hasCooldown(player, GOLEM_COOLDOWN_KEY)) return;

                        consumeItem(player);

                        IronGolem golem = (IronGolem) player.getLocation().getWorld().spawnEntity(player.getLocation(), EntityType.IRON_GOLEM);

                        golem.setCustomName("§cDefensor (" + TimeUtil.time(60 * 4) + ")");
                        golem.setCustomNameVisible(true);

                        golem.setMetadata(SPAWNED_BY_KEY, new FixedMetadataValue(plugin, team.getPlayers()));

                        new BukkitRunnable() {
                            int time = 60 * 4;

                            @Override
                            public void run() {
                                time--;

                                if (time <= 0 && golem.isValid()) {
                                    golem.remove();

                                    cancel();
                                    return;
                                }

                                golem.setCustomName("§cDefensor (" + TimeUtil.time(time) + ")");
                            }
                        }.runTaskTimer(plugin, 0, 20);

                        setCooldown(player, GOLEM_COOLDOWN_KEY, 120);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        if (activeHooks.containsKey(event.getPlayer().getUniqueId())) {
            activeHooks.get(event.getPlayer().getUniqueId()).remove();
            activeHooks.remove(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (activeHooks.containsKey(event.getPlayer().getUniqueId())) {
            activeHooks.get(event.getPlayer().getUniqueId()).remove();
            activeHooks.remove(event.getPlayer().getUniqueId());
        }
    }

    @SuppressWarnings("unchecked")
    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if (projectile instanceof Egg) {
            EggBridgeManager.end((Egg) projectile);
        }

        if (projectile instanceof Snowball snowball) {

            if (snowball.hasMetadata(SPAWNED_BY_KEY)) {
                List<Player> protectedPlayers = (List<Player>) snowball.getMetadata(SPAWNED_BY_KEY).stream()
                        .findFirst().map(MetadataValue::value).orElse(null);

                Location location = snowball.getLocation();

                for (int i = 0; i < 3; i++) {
                    Silverfish silverFish = (Silverfish) location.getWorld().spawnEntity(location, EntityType.SILVERFISH);

                    silverFish.setCustomName("§eTraça (" + 15 + "s)");
                    silverFish.setCustomNameVisible(true);

                    silverFish.setTarget(null);

                    silverFish.setMetadata(SPAWNED_BY_KEY, new FixedMetadataValue(plugin, protectedPlayers));
                    silverFish.setMetadata("ball", new FixedMetadataValue(plugin, snowball));
                }

                new BukkitRunnable() {
                    int time = 15;

                    @Override
                    public void run() {
                        time--;

                        List<Silverfish> entities = new ArrayList<>(snowball.getWorld().getEntitiesByClass(Silverfish.class));

                        entities.removeIf(entity -> !isSilverfishFromSnowball(entity, snowball));

                        if (time <= 0) {
                            entities.forEach(Entity::remove);
                            cancel();
                            return;
                        }

                        entities.forEach(entity -> entity.setCustomName("§eTraça (" + time + "s)"));
                    }
                }.runTaskTimer(plugin, 0L, 20L);
            }
        }

        if (projectile instanceof Fireball) {

            // Verifica se algum Fireball está próximo do impacto para evitar efeito duplicado
            List<Entity> nearbyEntities = projectile.getNearbyEntities(0.5, 0.5, 0.5);
            for (Entity entity : nearbyEntities) {
                if (entity instanceof Fireball) {
                    return;
                }
            }

            World world = projectile.getWorld();
            Location location = projectile.getLocation();

            int yield = 3;

            world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);

            List<Block> blocks = new ArrayList<>(Cuboid.getBlocksFromCenter(projectile, yield));

            blocks.removeIf(block -> block.getType().name().contains("ORE") || block.getType().equals(Material.EMERALD) || block.getType().equals(Material.DIAMOND) || block.getType().name().contains("INGOT"));

            EntityExplodeEvent entityExplodeEvent = new EntityExplodeEvent(projectile, location, blocks, yield);

            Bukkit.getPluginManager().callEvent(entityExplodeEvent);
        }
    }

    @SuppressWarnings("unchecked")
    @EventHandler
    public void entityTarget(EntityTargetLivingEntityEvent event) {
        if (event.getTarget() instanceof Player target) {
            Entity entity = event.getEntity();

            if (entity.hasMetadata(SPAWNED_BY_KEY)) {
                List<Player> protectedPlayers = (List<Player>) entity.getMetadata(SPAWNED_BY_KEY).stream()
                        .findFirst().map(MetadataValue::value).orElse(null);

                if (protectedPlayers == null) return;

                if (protectedPlayers.contains(target))
                    event.setCancelled(true);
            }
        }
    }

    @SuppressWarnings("unchecked")
    @EventHandler
    public void entityAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player target) {
            Entity entity = event.getEntity();

            if (entity.hasMetadata(SPAWNED_BY_KEY)) {
                List<Player> protectedPlayers = (List<Player>) entity.getMetadata(SPAWNED_BY_KEY).stream()
                        .findFirst().map(MetadataValue::value).orElse(null);

                if (protectedPlayers == null) return;

                if (protectedPlayers.contains(target))
                    event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        event.setDroppedExp(0);
    }

    @SuppressWarnings("unchecked")
    @EventHandler
    public void onEntityFindTarget(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (Room arena : BedWars.getManager().getArcade().getArenas()) {
                World world = arena.getWorld();

                if (world != null)
                    for (Entity entity : world.getEntities()) {
                        if (!(entity instanceof Creature creature) || !entity.hasMetadata(SPAWNED_BY_KEY)) continue;

                        List<Player> protectedPlayers = (List<Player>) entity.getMetadata(SPAWNED_BY_KEY).stream()
                                .findFirst().map(MetadataValue::value).orElse(null);

                        if (protectedPlayers == null || protectedPlayers.isEmpty()) continue;

                        // Pegando entidades próximas
                        for (Entity nearbyEntity : entity.getNearbyEntities(10, 10, 10)) {
                            if (!(nearbyEntity instanceof Player target)) continue;

                            User user = (User) User.of(target.getUniqueId());

                            if (user == null || user.isProtected() || !user.isState(PlayerState.PLAYING)) continue;

                            if (!protectedPlayers.contains(target)) {
                                creature.setTarget(target);
                                break;
                            }
                        }
                    }
            }
        }
    }

    private boolean isSilverfishFromSnowball(Silverfish entity, Snowball snowball) {
        return entity.isValid() && entity.hasMetadata("ball") && entity.getMetadata("ball").stream()
                .findFirst()
                .map(MetadataValue::value)
                .orElse(null) == snowball;
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) return;

        Arena arena = user.getArena();

        ItemStack item = event.getItem();

        switch (item.getType()) {
            case MILK_BUCKET: {
                event.setCancelled(true);

                user.getContext().setMilkTime(System.currentTimeMillis() + 30000L);

                player.sendMessage("§dLeite Mágico: §cVocê está imune de armadilhas por 30 segundos!");

                removeItemInHand(player);
                break;
            }

            case POTION: {
                int id = item.getDurability();

                event.setCancelled(true);

                switch (id) {
                    // Agilidade
                    case 2: {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 45, 1));

                        removeItemInHand(player);
                        break;
                    }

                    // Super Pulo V
                    case 11: {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 20 * 45, 4));

                        removeItemInHand(player);
                        break;
                    }

                    // Invisibilidade
                    case 14: {
                        /* Escondendo armaduras do jogador */
                        for (User arenaUser : arena.getUsers()) {
                            if (arenaUser == null) continue;

                            Player receiver = arenaUser.getPlayer();

                            if (!arenaUser.isPlayer() || arenaUser.getTeam() != null && !arenaUser.getTeam().equals(user.getTeam())) {
                                ProtocolHandler.hideArmor(player, receiver);
                                ProtocolHandler.hidePlayerName(player, receiver);
                            }
                        }

                        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20 * 30, 0));

                        Engine.getExecutor().sync(() -> arena.getPlayers().forEach(receiver -> {
                            ProtocolHandler.showArmor(player, receiver);
                            ProtocolHandler.showPlayerName(player, receiver);
                        }), 20 * 30);

                        removeItemInHand(player);
                        break;
                    }
                }

                break;
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInvisibilityDamage(PlayerDamageTargetEvent event) {
        Player player = event.getTarget(), damager = event.getDamager();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) return;

        Arena arena = user.getArena();

        if (!event.isCancelled() && player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);

            arena.getPlayers().forEach(receiver -> {
                ProtocolHandler.showArmor(player, receiver);
                ProtocolHandler.showPlayerName(player, receiver);
            });
        }
    }

    @EventHandler
    public void onPotionSplash(PotionSplashEvent event) {
        ItemStack potion = event.getPotion().getItem();

        if (potion == null || potion.getType().equals(Material.AIR)) return;

        // Lentidão Arremessável
        if (potion.getDurability() == 16394) {
            event.setCancelled(true);

            event.getAffectedEntities().forEach(entity -> entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20 * 5, 1)));
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) return;

        Player player = event.getPlayer();

        Block block = event.getBlock();
        World world = block.getWorld();

        Location location = block.getLocation();

        Arena arena = user.getArena();

        if (!event.isCancelled() && arena.isState(RoomState.PLAYING)) {
            consumeItem(player);

            if (block.getType().equals(Material.TNT)) {
                Location adjustedLocation = location.clone().add(0.5, 0.5, 0.5);

                // Criar holograma de contagem
                arena.getAliveUsers().forEach(target -> {
                    // Holograma de TNT ativado
                    if (target.getMember().getMetadata().isTntTimerEnabled()) {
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
                            }.runTaskTimer(BedWars.getInstance(), 0, 1);
                        }
                    }
                });

                TNTPrimed tntPrimed = world.spawn(adjustedLocation, TNTPrimed.class);

                block.setType(Material.AIR);

                tntPrimed.setIsIncendiary(false);
                tntPrimed.setYield(0);
                tntPrimed.setFuseTicks(60);
                tntPrimed.setFireTicks(0);

                tntPrimed.setVelocity(new Vector(0, 0, 0));
                tntPrimed.teleport(adjustedLocation);

                world.playSound(adjustedLocation, Sound.FUSE, 1F, 0.8F);
            }

            if (arena.isType(RoomType.CASUAL) && block.getType().equals(Material.SLIME_BLOCK)) {
                if (!block.hasMetadata("jumper"))
                    block.setMetadata("jumper", new FixedMetadataValue(plugin, true));

                ParticleBuilder particle = new ParticleBuilder(ParticleEffect.VILLAGER_HAPPY, location.clone().add(0.5, 0.5, 0.5));

                particle.setSpeed(0.15f)
                        .setAmount(25)
                        .display();

                world.playSound(location, Sound.FALL_BIG, 2, 2f);

                Engine.getExecutor().sync(() -> block.setType(Material.AIR), 20 * 8);
            }
        }
    }

    @EventHandler
    public void blockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        Block block = event.getBlock();

        if (block.hasMetadata("jumper"))
            event.setCancelled(true);
    }

    @EventHandler
    public void jumper(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) return;

        Arena arena = user.getArena();

        Block down = event.getTo().getBlock().getRelative(BlockFace.DOWN);

        if (arena.isType(RoomType.CASUAL) && arena.isState(RoomState.PLAYING)) {

            if (down.getType().equals(Material.SLIME_BLOCK) && down.hasMetadata("jumper")) {
                Vector vector = player.getEyeLocation().getDirection().multiply(1.1F).setY(0.96F);

                player.setFallDistance(-1.0F);
                player.setVelocity(vector);

                player.playSound(player.getLocation(), Sound.NOTE_PLING, 1f, 1f);
            }
        }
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

            blocks.removeIf(block -> block.getType().name().contains("ORE") || block.getType().equals(Material.EMERALD) || block.getType().equals(Material.DIAMOND) || block.getType().name().contains("INGOT"));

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

            Engine.getExecutor().sync(() -> {
                List<Block> blocks = event.blockList()
                        .stream()
                        .filter(block -> BLOCKS_PERMITTED_TO_EXPLODE.contains(block.getType()) && arena.isReversible(block))
                        .limit(Engine.getRandom().ints(5, 8).findFirst().orElse(5))
                        .toList();

                for (Block block : blocks) {
                    if (block.isEmpty()) continue;

                    block.breakNaturally();
                }
            }, 2L);
        }
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Egg egg) {

            if (egg.getShooter() instanceof Player shooter) {

                User user = (User) User.of(shooter.getUniqueId());

                if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) return;

                EggBridgeManager.save(new EggBridgeTask(egg, shooter, user.getArena(), user.getTeam().getColor()));
            }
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

        cooldown.setShowBar(user.getMember().getMetadata().isShowBar());

        BukkitEngine.getManager().getCooldown().addCooldown(player, cooldown);
    }
}
