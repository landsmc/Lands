package net.server.lands.arcade.game.list.fireball;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import net.server.lands.engine.util.list.serialization.Serialization;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static net.server.lands.arcade.game.list.fireball.assets.FireballAssets.*;
import static net.server.lands.engine.util.list.bukkit.BukkitUtil.consumeItem;

@IgnoreEvent
public class Fireball1v1 extends Arcade {

    public Fireball1v1(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_FIREBALL_1V1, mapSource, minRooms, maxRooms);

        setStyle(ArcadeStyle.BED);

        getBlocksAllowedToBreak().addAll(Arrays.asList(Material.WOOD, Material.ENDER_STONE));
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            User user = (User) User.of(player.getUniqueId());

            BukkitUtil.sendLeatherArmor(player, user.getTeam().getRgb());

            String base64 = user.getMember().getArcadeMenuBase64(getType());

            if (base64 != null)
                Serialization.sendInventoryToPlayerFromBase64WithColor(player, base64, Material.WOOL, ColorUtil.getIdByColor(user.getTeam().getColor()));
        } else
            handleDefaultHotbar(player);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBedBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {
            User user = (User) User.of(player.getUniqueId());

            TeamPreset team = user.getTeam();

            Arena arena = user.getArena();

            Block block = event.getBlock();

            boolean canDestruct = arena.getTeamsList().stream().anyMatch(search -> {
                Location bed = search.getBedLocation();

                return DESTRUCTIBLE_BLOCKS.contains(block.getType()) && bed.distance(block.getLocation()) <= 3;
            });

            if (!block.getType().name().contains("BED")) {
                event.setCancelled(!canDestruct);
            } else {
                TeamPreset found = arena.getTeamByBed(block.getLocation());

                if (team.isYourBed(block.getLocation())) {
                    event.setCancelled(true);

                    player.sendMessage("§cVocê não pode destruir a sua própria cama.");
                    return;
                }

                if (found == null) {
                    event.setCancelled(true);

                    player.sendMessage("§cA cama do time não foi encontrada.");
                    return;
                }

                block.setType(Material.AIR);

                arena.send("",
                        "§f§lCAMA DESTRUÍDA §f" + Constant.ARROW_SYMBOL + "§7 A " + found.getColor() + "Cama do " + found.getName()
                                + "§7 foi destruída por " + team.getColor() + player.getName() + "§7.",
                        "");

                arena.sound(Sound.ENDERDRAGON_GROWL, 13, 1);

                this.updateTeamStyleAll(arena);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.hasItem() && event.getAction().name().contains("RIGHT") && isAllowedToReceive(player)) {
            ItemStack hand = player.getItemInHand();

            if (hand == null || hand.getType() == Material.AIR) return;

            // Fireball
            if (hand.isType(Material.FIREBALL)) {

                if (hasCooldown(player, "Fireball")) return;

                Fireball fireball = player.launchProjectile(Fireball.class);

                fireball.getWorld().playSound(fireball.getLocation(), Sound.GHAST_FIREBALL, 1, 1);

                fireball.setYield(0);
                fireball.setFireTicks(0);
                fireball.setIsIncendiary(false);

                setCooldown(player, "Fireball", 1);

                consumeItem(player);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onTNTPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {
            Block block = event.getBlockPlaced();

            if (isNearSpawn(player, block.getLocation())) {
                event.setCancelled(true);
                return;
            }

            User user = (User) User.of(player.getUniqueId());

            Arena arena = user.getArena();

            Location location = block.getLocation().clone();
            World world = block.getWorld();

            if (arena.isState(RoomState.PLAYING)) {
                consumeItem(player);

                if (block.getType() == Material.TNT) {
                    // Ajusta a localização para o centro do bloco
                    location = location.add(0.5, 0.5, 0.5);

                    TNTPrimed tntPrimed = world.spawn(location, TNTPrimed.class);

                    block.setType(Material.AIR);

                    tntPrimed.setIsIncendiary(false);
                    tntPrimed.setYield(0);
                    tntPrimed.setFuseTicks(40);
                    tntPrimed.setFireTicks(0);

                    tntPrimed.setVelocity(new Vector(0, 0, 0));
                    tntPrimed.teleport(location);

                    world.playSound(location, Sound.FUSE, 1F, 0.8F);
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && CAUSES.contains(event.getCause())) {
            Player player = (Player) event.getEntity();

            if (!isAllowedToReceive(player)) return;

            event.setDamage(0.1);

            double horizontal = 11.5;

            Vector direction = player.getVelocity().multiply(horizontal).setY(0.3);

            player.setVelocity(direction);
        }
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        Location location = event.getLocation();

        World world = location.getWorld();

        if (!isArena(world)) return;

        Arena arena = (Arena) getArena(world);

        if (event.getEntity() instanceof TNTPrimed && event.blockList().isEmpty()) {
            int yield = 3;

            world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);

            List<Block> blocks = new ArrayList<>(Cuboid.getBlocksFromCenter(event.getEntity(), yield));

            EntityExplodeEvent entityExplodeEvent = new EntityExplodeEvent(event.getEntity(), location, blocks, yield);

            Bukkit.getPluginManager().callEvent(entityExplodeEvent);
        }

        event.setCancelled(true);

        if (arena != null) {

            Engine.getService().runTask(() -> {
                List<Block> blocks = event.blockList()
                        .stream()
                        .filter(block -> {
                            final boolean isDestructible = arena.getTeamsList().stream().anyMatch(team -> {
                                Location bedLocation = team.getBedLocation();

                                return DESTRUCTIBLE_BLOCKS.contains(block.getType()) && bedLocation.distance(block.getLocation()) <= 8;
                            });

                            return isDestructible || BLOCKS_PERMITTED_TO_EXPLODE.contains(block.getType()) && arena.isReversible(block);
                        })
                        .limit(Engine.getRandom().ints(5, 9).findFirst().orElse(5))
                        .collect(Collectors.toList());

                blocks.forEach(Block::breakNaturally);
            }, 2L);
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if (projectile instanceof org.bukkit.entity.Fireball) {
            World world = projectile.getWorld();

            Location location = projectile.getLocation();

            int yield = 3;

            world.createExplosion(location.getX(), location.getY(), location.getZ(), yield, false, false);

            List<Block> blocks = new ArrayList<>(Cuboid.getBlocksFromCenter(projectile, yield));

            EntityExplodeEvent entityExplodeEvent = new EntityExplodeEvent(projectile, location, blocks, yield);

            Bukkit.getPluginManager().callEvent(entityExplodeEvent);
        }
    }

}
